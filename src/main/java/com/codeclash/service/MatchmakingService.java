package com.codeclash.service;

import com.codeclash.domain.Match;
import com.codeclash.domain.Problem;
import com.codeclash.domain.User;
import com.codeclash.dto.MatchDto;
import com.codeclash.dto.WsMessages.*;
import com.codeclash.repository.MatchRepository;
import com.codeclash.repository.ProblemRepository;
import com.codeclash.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Matchmaking pool. A single-threaded scheduler ticks every second to pair waiting users.
 * The pool is a ConcurrentHashMap keyed by username → QueueEntry.
 * Pairing is done in a synchronized block to prevent double-booking.
 */
@Service
public class MatchmakingService {

    private static final Logger log = LoggerFactory.getLogger(MatchmakingService.class);

    record QueueEntry(User user, Instant joinedAt, int eloBandOverride) {}

    private final ConcurrentHashMap<String, QueueEntry> pool = new ConcurrentHashMap<>();

    private final UserRepository userRepository;
    private final MatchRepository matchRepository;
    private final ProblemRepository problemRepository;
    private final SimpMessagingTemplate messaging;

    private final int matchDurationMinutes;
    private final int eloBandInitial;
    private final int eloBandIncrement;
    private final int eloBandMax;

    public MatchmakingService(
            UserRepository userRepository,
            MatchRepository matchRepository,
            ProblemRepository problemRepository,
            SimpMessagingTemplate messaging,
            @Value("${app.match-duration-minutes:15}") int matchDurationMinutes,
            @Value("${app.matchmaking-elo-band-initial:200}") int eloBandInitial,
            @Value("${app.matchmaking-elo-band-increment:50}") int eloBandIncrement,
            @Value("${app.matchmaking-elo-band-max:800}") int eloBandMax) {
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
        this.problemRepository = problemRepository;
        this.messaging = messaging;
        this.matchDurationMinutes = matchDurationMinutes;
        this.eloBandInitial = eloBandInitial;
        this.eloBandIncrement = eloBandIncrement;
        this.eloBandMax = eloBandMax;
    }

    public void joinQueue(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new NoSuchElementException("User not found: " + username));
        pool.put(username, new QueueEntry(user, Instant.now(), eloBandInitial));
        log.info("User {} joined matchmaking queue (elo={})", username, user.getElo());
        broadcastQueueSize();
    }

    public void leaveQueue(String username) {
        pool.remove(username);
        log.info("User {} left matchmaking queue", username);
        broadcastQueueSize();
    }

    public boolean isInQueue(String username) {
        return pool.containsKey(username);
    }

    public int queueSize() {
        return pool.size();
    }

    /**
     * Single-threaded matchmaker tick: runs every 1 second.
     * Synchronized to prevent concurrent pairing (the classic race condition).
     */
    @Scheduled(fixedDelay = 1000)
    public synchronized void tick() {
        if (pool.size() < 2) return;

        List<QueueEntry> candidates = new ArrayList<>(pool.values());
        candidates.sort(Comparator.comparingInt(e -> e.user().getElo()));

        Set<String> paired = new HashSet<>();

        for (int i = 0; i < candidates.size() - 1; i++) {
            QueueEntry a = candidates.get(i);
            if (paired.contains(a.user().getUsername())) continue;

            for (int j = i + 1; j < candidates.size(); j++) {
                QueueEntry b = candidates.get(j);
                if (paired.contains(b.user().getUsername())) continue;

                int band = eloBandForWaitTime(a) + eloBandForWaitTime(b);
                if (Math.abs(a.user().getElo() - b.user().getElo()) <= band) {
                    // Atomically remove both from pool before pairing
                    boolean removedA = pool.remove(a.user().getUsername(), a);
                    boolean removedB = pool.remove(b.user().getUsername(), b);
                    if (removedA && removedB) {
                        paired.add(a.user().getUsername());
                        paired.add(b.user().getUsername());
                        createMatch(a.user(), b.user());
                        broadcastQueueSize();
                        break;
                    } else {
                        // Put back if one of them was already removed by another thread (shouldn't happen since we're synchronized, but defensive)
                        if (removedA) pool.put(a.user().getUsername(), a);
                        if (removedB) pool.put(b.user().getUsername(), b);
                    }
                }
            }
        }
    }

    private int eloBandForWaitTime(QueueEntry entry) {
        long secondsWaiting = Instant.now().getEpochSecond() - entry.joinedAt().getEpochSecond();
        int increments = (int) (secondsWaiting / 10); // widen every 10 seconds
        return Math.min(eloBandInitial + increments * eloBandIncrement, eloBandMax);
    }

    @Transactional
    void createMatch(User white, User black) {
        List<Problem> problems = problemRepository.findAll();
        if (problems.isEmpty()) throw new IllegalStateException("No problems seeded in database");
        Problem problem = problems.get(new Random().nextInt(problems.size()));

        Match match = new Match();
        match.setPlayerWhite(white);
        match.setPlayerBlack(black);
        match.setProblem(problem);
        match.setStatus(Match.Status.IN_PROGRESS);
        match.setStartedAt(Instant.now());
        match = matchRepository.save(match);

        long deadlineMs = Instant.now().plusSeconds(matchDurationMinutes * 60L).toEpochMilli();
        MatchDto matchDto = MatchDto.from(match);

        MatchFoundMessage msgToWhite = new MatchFoundMessage(matchDto, black.getUsername(), deadlineMs);
        MatchFoundMessage msgToBlack = new MatchFoundMessage(matchDto, white.getUsername(), deadlineMs);

        messaging.convertAndSendToUser(white.getUsername(), "/queue/match", msgToWhite);
        messaging.convertAndSendToUser(black.getUsername(), "/queue/match", msgToBlack);

        log.info("Match {} created: {} vs {} on problem '{}'",
                match.getId(), white.getUsername(), black.getUsername(), problem.getTitle());
    }

    private void broadcastQueueSize() {
        messaging.convertAndSend("/topic/queue-status", new QueueStatusMessage(pool.size()));
    }
}
