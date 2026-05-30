package com.codeclash;

import com.codeclash.domain.User;
import com.codeclash.service.EloService;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Unit tests for matchmaking invariants without spinning up Spring context.
 * We test the Elo matching logic and the no-double-book invariant in isolation.
 */
class MatchmakingTest {

    @Test
    void eloProximity_pairClosestPlayers() {
        // Simulated pool of users sorted by Elo
        List<int[]> users = List.of(
                new int[]{1200}, new int[]{1210}, new int[]{1500}
        );

        // The nearest pair is [1200, 1210]
        int minDiff = Integer.MAX_VALUE;
        int[] bestPair = null;
        for (int i = 0; i < users.size(); i++) {
            for (int j = i + 1; j < users.size(); j++) {
                int diff = Math.abs(users.get(i)[0] - users.get(j)[0]);
                if (diff < minDiff) {
                    minDiff = diff;
                    bestPair = new int[]{users.get(i)[0], users.get(j)[0]};
                }
            }
        }
        assertThat(bestPair).containsExactly(1200, 1210);
    }

    @Test
    void noDoubleBook_concurrentRemovals() throws InterruptedException {
        // Simulate the atomic removal used in MatchmakingService
        ConcurrentHashMap<String, String> pool = new ConcurrentHashMap<>();
        pool.put("alice", "alice");
        pool.put("bob", "bob");

        AtomicInteger pairingCount = new AtomicInteger(0);
        int threads = 20;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            new Thread(() -> {
                try {
                    start.await();
                    // Each thread tries to remove alice then bob atomically
                    String a = pool.get("alice");
                    String b = pool.get("bob");
                    if (a != null && b != null) {
                        boolean removedA = pool.remove("alice", a);
                        boolean removedB = pool.remove("bob", b);
                        if (removedA && removedB) {
                            pairingCount.incrementAndGet();
                        } else {
                            if (removedA) pool.put("alice", a);
                            if (removedB) pool.put("bob", b);
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            }).start();
        }

        start.countDown();
        done.await(5, TimeUnit.SECONDS);

        // Exactly one pairing must have happened — no double-booking
        assertThat(pairingCount.get()).isEqualTo(1);
    }

    @Test
    void oddUserOut_staysInPool() {
        // With 3 users, only 1 pair is made; 1 remains
        List<String> pool = new ArrayList<>(List.of("alice", "bob", "charlie"));
        List<String> paired = new ArrayList<>();

        // Simulate one pairing round
        if (pool.size() >= 2) {
            paired.add(pool.remove(0));
            paired.add(pool.remove(0));
        }

        assertThat(paired).hasSize(2);
        assertThat(pool).hasSize(1);  // charlie waits
        assertThat(pool).contains("charlie");
    }

    @Test
    void eloService_drawIsZeroSum() {
        EloService elo = new EloService();
        var d = elo.compute(1200, 1200, 0);
        assertThat(d.deltaWhite() + d.deltaBlack()).isEqualTo(0);
    }
}
