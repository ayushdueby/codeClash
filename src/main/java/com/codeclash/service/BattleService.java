package com.codeclash.service;

import com.codeclash.domain.Match;
import com.codeclash.domain.Submission;
import com.codeclash.domain.User;
import com.codeclash.dto.MatchDto;
import com.codeclash.dto.SubmissionDto;
import com.codeclash.dto.WsMessages.*;
import com.codeclash.repository.MatchRepository;
import com.codeclash.repository.SubmissionRepository;
import com.codeclash.repository.UserRepository;
import com.codeclash.service.judge.CodeJudge;
import com.codeclash.service.judge.CodeJudge.JudgeResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class BattleService {

    private static final Logger log = LoggerFactory.getLogger(BattleService.class);

    private final MatchRepository matchRepository;
    private final SubmissionRepository submissionRepository;
    private final UserRepository userRepository;
    private final CodeJudge codeJudge;
    private final EloService eloService;
    private final SimpMessagingTemplate messaging;
    private final int matchDurationMinutes;

    // Grace period: record disconnect time and only abandon after 30s.
    // This prevents navigation-caused WS reconnects from abandoning the match.
    private final java.util.concurrent.ConcurrentHashMap<String, Instant> pendingAbandons =
            new java.util.concurrent.ConcurrentHashMap<>();

    public BattleService(
            MatchRepository matchRepository,
            SubmissionRepository submissionRepository,
            UserRepository userRepository,
            CodeJudge codeJudge,
            EloService eloService,
            SimpMessagingTemplate messaging,
            @org.springframework.beans.factory.annotation.Value("${app.match-duration-minutes:15}") int matchDurationMinutes) {
        this.matchRepository = matchRepository;
        this.submissionRepository = submissionRepository;
        this.userRepository = userRepository;
        this.codeJudge = codeJudge;
        this.eloService = eloService;
        this.messaging = messaging;
        this.matchDurationMinutes = matchDurationMinutes;
    }

    @Transactional
    public SubmissionDto submit(UUID matchId, String username, String code) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NoSuchElementException("Match not found: " + matchId));

        if (match.getStatus() != Match.Status.IN_PROGRESS) {
            throw new IllegalStateException("Match is not in progress");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + username));

        // Verify user is a participant
        boolean isWhite = match.getPlayerWhite().getId().equals(user.getId());
        boolean isBlack = match.getPlayerBlack().getId().equals(user.getId());
        if (!isWhite && !isBlack) {
            throw new IllegalArgumentException("User is not a participant in this match");
        }

        // Check for existing submission (no re-submits)
        List<Submission> existing = submissionRepository.findByMatch(match);
        boolean alreadySubmitted = existing.stream()
                .anyMatch(s -> s.getUser().getId().equals(user.getId()));
        if (alreadySubmitted) {
            throw new IllegalStateException("Already submitted for this match");
        }

        // User is clearly still present — cancel any pending abandon
        cancelPendingAbandon(username);

        Submission submission = new Submission(match, user, code);
        submission = submissionRepository.save(submission);

        // Notify opponent
        String opponentUsername = isWhite
                ? match.getPlayerBlack().getUsername()
                : match.getPlayerWhite().getUsername();
        messaging.convertAndSendToUser(opponentUsername, "/queue/match",
                new MatchStateMessage(matchId, match.getStatus().name(), "OPPONENT_SUBMITTED", null));

        existing = submissionRepository.findByMatch(match);
        if (existing.size() == 2) {
            triggerJudging(match, existing);
        }

        return SubmissionDto.from(submission);
    }

    private void triggerJudging(Match match, List<Submission> submissions) {
        match.setStatus(Match.Status.JUDGING);
        matchRepository.save(match);

        notifyBoth(match, new MatchStateMessage(match.getId(), "JUDGING", "JUDGING", null));

        // Run judging on a virtual thread to not block the request thread
        Thread.ofVirtual().start(() -> runJudging(match.getId()));
    }

    @Transactional
    void runJudging(UUID matchId) {
        Match match = matchRepository.findById(matchId).orElseThrow();
        List<Submission> submissions = submissionRepository.findByMatch(match);

        Submission subWhite = submissions.stream()
                .filter(s -> s.getUser().getId().equals(match.getPlayerWhite().getId()))
                .findFirst().orElse(null);
        Submission subBlack = submissions.stream()
                .filter(s -> s.getUser().getId().equals(match.getPlayerBlack().getId()))
                .findFirst().orElse(null);

        // If a player never submitted, create a zero-score placeholder
        if (subWhite == null) {
            subWhite = new Submission(match, match.getPlayerWhite(), "// no submission");
            subWhite = submissionRepository.save(subWhite);
        }
        if (subBlack == null) {
            subBlack = new Submission(match, match.getPlayerBlack(), "// no submission");
            subBlack = submissionRepository.save(subBlack);
        }

        JudgeResult result;
        try {
            result = codeJudge.judge(match.getProblem(), subWhite, subBlack);
        } catch (Exception e) {
            log.error("Judge threw unexpected exception for match {}: {}", matchId, e.getMessage(), e);
            // Fallback: draw
            result = new JudgeResult(
                    new CodeJudge.PlayerScore(0, 0, "Judging error"),
                    new CodeJudge.PlayerScore(0, 0, "Judging error"),
                    JudgeResult.Outcome.DRAW, "Error during judging");
        }

        // Persist scores on submissions
        applyScores(subWhite, result.playerA());
        applyScores(subBlack, result.playerB());
        submissionRepository.save(subWhite);
        submissionRepository.save(subBlack);

        // Determine winner
        User white = match.getPlayerWhite();
        User black = match.getPlayerBlack();
        int outcome = switch (result.winner()) {
            case A -> 1;   // white wins
            case B -> -1;  // black wins
            case DRAW -> 0;
        };

        EloService.EloDelta delta = eloService.compute(white.getElo(), black.getElo(), outcome);

        match.setStatus(Match.Status.COMPLETE);
        match.setEndedAt(Instant.now());
        match.setEloDeltaWhite(delta.deltaWhite());
        match.setEloDeltaBlack(delta.deltaBlack());

        if (outcome == 1) match.setWinner(white);
        else if (outcome == -1) match.setWinner(black);

        matchRepository.save(match);

        // Update user Elo and stats
        white.setElo(white.getElo() + delta.deltaWhite());
        black.setElo(black.getElo() + delta.deltaBlack());
        white.setGamesPlayed(white.getGamesPlayed() + 1);
        black.setGamesPlayed(black.getGamesPlayed() + 1);
        if (outcome == 1) { white.setWins(white.getWins() + 1); black.setLosses(black.getLosses() + 1); }
        else if (outcome == -1) { black.setWins(black.getWins() + 1); white.setLosses(white.getLosses() + 1); }
        else { white.setDraws(white.getDraws() + 1); black.setDraws(black.getDraws() + 1); }
        userRepository.save(white);
        userRepository.save(black);

        // Broadcast result
        MatchResultMessage resultMsg = new MatchResultMessage(
                match.getWinner() != null ? match.getWinner().getId() : null,
                match.getWinner() != null ? match.getWinner().getUsername() : null,
                delta.deltaWhite(), delta.deltaBlack(),
                SubmissionDto.from(subWhite), SubmissionDto.from(subBlack)
        );
        notifyBoth(match, new MatchStateMessage(matchId, "COMPLETE", "RESULT", resultMsg));
        log.info("Match {} judged. Winner: {}", matchId,
                match.getWinner() != null ? match.getWinner().getUsername() : "DRAW");
    }

    private void applyScores(Submission s, CodeJudge.PlayerScore score) {
        s.setAiCorrectnessScore(score.correctness());
        s.setAiQualityScore(score.quality());
        s.setAiTotalScore((int) Math.round(score.correctness() * 0.7 + score.quality() * 0.3));
        s.setAiFeedback(score.feedback());
    }

    /**
     * Scheduled deadline check: every 30 seconds, find IN_PROGRESS matches past their deadline
     * and trigger judging with whatever submissions exist.
     */
    @Scheduled(fixedDelay = 30_000)
    @Transactional
    public void checkDeadlines() {
        Instant cutoff = Instant.now().minusSeconds(matchDurationMinutes * 60L);
        matchRepository.findAll().stream()
                .filter(m -> m.getStatus() == Match.Status.IN_PROGRESS
                        && m.getStartedAt() != null
                        && m.getStartedAt().isBefore(cutoff))
                .forEach(m -> {
                    log.info("Match {} deadline exceeded; triggering judging", m.getId());
                    List<Submission> subs = submissionRepository.findByMatch(m);
                    triggerJudging(m, subs);
                });
    }

    /**
     * Called immediately on WS disconnect. We don't abandon instantly —
     * we give the client 30 seconds to reconnect (covers page navigation,
     * brief network drops, SockJS reconnect). A scheduled task does the
     * actual abandonment.
     */
    public void handleDisconnect(String username) {
        log.info("User {} disconnected — starting 30s grace period", username);
        pendingAbandons.put(username, Instant.now());
    }

    /**
     * Called when the user successfully submits or reconnects.
     * Cancels any pending abandon for this user.
     */
    public void cancelPendingAbandon(String username) {
        if (pendingAbandons.remove(username) != null) {
            log.info("User {} reconnected / submitted — abandon cancelled", username);
        }
    }

    /**
     * Every 10 seconds: flush any disconnects older than 30 seconds.
     */
    @Scheduled(fixedDelay = 10_000)
    @Transactional
    public void processPendingAbandons() {
        Instant cutoff = Instant.now().minusSeconds(30);
        pendingAbandons.entrySet().removeIf(entry -> {
            if (entry.getValue().isBefore(cutoff)) {
                doAbandon(entry.getKey());
                return true;
            }
            return false;
        });
    }

    private void doAbandon(String username) {
        userRepository.findByUsername(username).ifPresent(user ->
                matchRepository.findAll().stream()
                        .filter(m -> m.getStatus() == Match.Status.IN_PROGRESS
                                && (m.getPlayerWhite().getId().equals(user.getId())
                                    || m.getPlayerBlack().getId().equals(user.getId())))
                        .forEach(m -> {
                            log.info("User {} grace period expired; marking match {} ABANDONED", username, m.getId());
                            m.setStatus(Match.Status.ABANDONED);
                            m.setEndedAt(Instant.now());
                            User opponent = m.getPlayerWhite().getId().equals(user.getId())
                                    ? m.getPlayerBlack() : m.getPlayerWhite();
                            m.setWinner(opponent);
                            matchRepository.save(m);
                            messaging.convertAndSendToUser(opponent.getUsername(), "/queue/match",
                                    new MatchStateMessage(m.getId(), "ABANDONED", "OPPONENT_DISCONNECTED", null));
                        })
        );
    }

    private void notifyBoth(Match match, MatchStateMessage msg) {
        messaging.convertAndSendToUser(match.getPlayerWhite().getUsername(), "/queue/match", msg);
        messaging.convertAndSendToUser(match.getPlayerBlack().getUsername(), "/queue/match", msg);
    }
}
