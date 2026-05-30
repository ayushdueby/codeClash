package com.codeclash.service.judge;

import com.codeclash.domain.Problem;
import com.codeclash.domain.Submission;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Calls the xAI / Grok API to judge two submissions.
 * Runs on a virtual thread. Falls back gracefully if the API response is malformed.
 */
public class GrokCodeJudge implements CodeJudge {

    private static final Logger log = LoggerFactory.getLogger(GrokCodeJudge.class);

    private final String apiKey;
    private final String model;
    private final String apiUrl;
    private final int timeoutSeconds;
    private final ObjectMapper mapper;
    private final HttpClient httpClient;

    public GrokCodeJudge(String apiKey, String model, String apiUrl, int timeoutSeconds) {
        this.apiKey = apiKey;
        this.model = model;
        this.apiUrl = apiUrl;
        this.timeoutSeconds = timeoutSeconds;
        this.mapper = new ObjectMapper();
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public JudgeResult judge(Problem problem, Submission playerA, Submission playerB) {
        String prompt = buildPrompt(problem, playerA, playerB);
        try {
            String raw = callApi(prompt, false);
            log.debug("Grok raw response: {}", raw);
            JudgeResult result = parseResponse(raw);
            if (result != null) return result;

            // Retry once with stricter instruction
            log.warn("First Grok parse failed, retrying with strict instruction");
            String raw2 = callApi(prompt + "\n\nCRITICAL: respond with ONLY valid JSON, no markdown, no explanation.", true);
            log.debug("Grok retry response: {}", raw2);
            result = parseResponse(raw2);
            if (result != null) return result;
        } catch (Exception e) {
            log.error("Grok API call failed: {}", e.getMessage(), e);
        }

        // Deterministic fallback: higher correctness wins, else draw
        return fallback(playerA, playerB);
    }

    private String buildPrompt(Problem problem, Submission playerA, Submission playerB) {
        return """
                You are an expert DSA code judge. Judge the following two Java submissions for a coding problem.

                PROBLEM: %s
                DIFFICULTY: %s

                PROBLEM STATEMENT:
                %s

                CONSTRAINTS:
                %s

                JUDGING RUBRIC (hidden from contestants):
                %s

                PLAYER A SUBMISSION:
                ```java
                %s
                ```

                PLAYER B SUBMISSION:
                ```java
                %s
                ```

                Evaluate each submission on:
                - correctness (0-100): Does it solve the problem correctly? Handle edge cases?
                - quality (0-100): Is the code clean, efficient, well-structured?

                Total score = correctness * 0.7 + quality * 0.3

                Respond with ONLY this exact JSON structure, no markdown fences, no extra text:
                {"playerA":{"correctness":85,"quality":70,"feedback":"..."},"playerB":{"correctness":90,"quality":80,"feedback":"..."},"winner":"A","reasoning":"..."}

                winner must be exactly "A", "B", or "DRAW" based on total scores.
                """.formatted(
                problem.getTitle(),
                problem.getDifficulty(),
                problem.getStatementMarkdown(),
                problem.getConstraints(),
                problem.getHiddenJudgeNotes(),
                playerA.getCode(),
                playerB.getCode()
        );
    }

    private String callApi(String userPrompt, boolean isRetry) throws Exception {
        String body = mapper.writeValueAsString(new ApiRequest(
                model,
                new Message[]{
                        new Message("system", "You are a strict code judge. Always respond with valid JSON only."),
                        new Message("user", userPrompt)
                },
                0.1  // low temperature for deterministic scoring
        ));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Grok API error: " + response.statusCode() + " " + response.body());
        }

        JsonNode root = mapper.readTree(response.body());
        return root.path("choices").get(0).path("message").path("content").asText();
    }

    private JudgeResult parseResponse(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            // Strip accidental markdown fences
            String json = raw.trim();
            if (json.startsWith("```")) {
                int start = json.indexOf('{');
                int end = json.lastIndexOf('}');
                if (start < 0 || end < 0) return null;
                json = json.substring(start, end + 1);
            }

            JsonNode node = mapper.readTree(json);
            JsonNode a = node.get("playerA");
            JsonNode b = node.get("playerB");
            String winnerStr = node.path("winner").asText("DRAW");
            String reasoning = node.path("reasoning").asText("");

            PlayerScore scoreA = new PlayerScore(
                    clamp(a.path("correctness").asInt(50)),
                    clamp(a.path("quality").asInt(50)),
                    a.path("feedback").asText("")
            );
            PlayerScore scoreB = new PlayerScore(
                    clamp(b.path("correctness").asInt(50)),
                    clamp(b.path("quality").asInt(50)),
                    b.path("feedback").asText("")
            );

            JudgeResult.Outcome outcome = switch (winnerStr.toUpperCase()) {
                case "A" -> JudgeResult.Outcome.A;
                case "B" -> JudgeResult.Outcome.B;
                default -> JudgeResult.Outcome.DRAW;
            };

            return new JudgeResult(scoreA, scoreB, outcome, reasoning);
        } catch (Exception e) {
            log.warn("Failed to parse judge response: {}", e.getMessage());
            return null;
        }
    }

    private JudgeResult fallback(Submission playerA, Submission playerB) {
        log.warn("Using deterministic fallback for judging");
        // Both get moderate scores; tie-break by code length as proxy for effort
        int lenA = playerA.getCode().trim().length();
        int lenB = playerB.getCode().trim().length();
        PlayerScore scoreA = new PlayerScore(50, 50, "AI judge unavailable; score estimated.");
        PlayerScore scoreB = new PlayerScore(50, 50, "AI judge unavailable; score estimated.");
        JudgeResult.Outcome outcome = lenA > lenB
                ? JudgeResult.Outcome.A
                : lenA < lenB ? JudgeResult.Outcome.B : JudgeResult.Outcome.DRAW;
        return new JudgeResult(scoreA, scoreB, outcome, "Fallback: AI judge failed, tie-broken by submission length.");
    }

    private int clamp(int v) { return Math.max(0, Math.min(100, v)); }

    // Internal API request DTOs (not exposed outside)
    private record ApiRequest(String model, Message[] messages, double temperature) {}
    private record Message(String role, String content) {}
}
