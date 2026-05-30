package com.codeclash.service.judge;

import com.codeclash.domain.Problem;
import com.codeclash.domain.Submission;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Deterministic mock judge for local dev and tests (no API key required).
 * Awards scores based on code length as a simple proxy, never crashes.
 */
public class MockCodeJudge implements CodeJudge {

    private static final Logger log = LoggerFactory.getLogger(MockCodeJudge.class);

    @Override
    public JudgeResult judge(Problem problem, Submission playerA, Submission playerB) {
        log.info("MockCodeJudge judging match for problem: {}", problem.getTitle());

        // Use code length as a simple deterministic heuristic
        int lenA = playerA.getCode().trim().length();
        int lenB = playerB.getCode().trim().length();

        // Score scaled to 0-100, capped
        int correctnessA = Math.min(100, 60 + (lenA / 10));
        int correctnessB = Math.min(100, 60 + (lenB / 10));
        int qualityA = Math.min(100, 70);
        int qualityB = Math.min(100, 65);

        PlayerScore scoreA = new PlayerScore(correctnessA, qualityA, "Mock feedback: solution looks reasonable.");
        PlayerScore scoreB = new PlayerScore(correctnessB, qualityB, "Mock feedback: solution looks reasonable.");

        JudgeResult result = new JudgeResult(scoreA, scoreB, null, "Mock judge: longer code scored higher.");

        int totalA = result.totalScoreA();
        int totalB = result.totalScoreB();
        JudgeResult.Outcome outcome = totalA > totalB
                ? JudgeResult.Outcome.A
                : totalA < totalB ? JudgeResult.Outcome.B : JudgeResult.Outcome.DRAW;

        return new JudgeResult(scoreA, scoreB, outcome, "Mock judge decision.");
    }
}
