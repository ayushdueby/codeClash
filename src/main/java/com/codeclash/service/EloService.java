package com.codeclash.service;

import org.springframework.stereotype.Service;

/**
 * Standard Elo rating system, K=32.
 * Score: 1.0 = win, 0.5 = draw, 0.0 = loss.
 */
@Service
public class EloService {

    private static final int K = 32;

    public record EloDelta(int deltaWhite, int deltaBlack) {}

    /**
     * Returns Elo deltas for white and black.
     * outcome: 1=white wins, -1=black wins, 0=draw.
     */
    public EloDelta compute(int whiteElo, int blackElo, int outcome) {
        double expectedWhite = expected(whiteElo, blackElo);
        double expectedBlack = 1.0 - expectedWhite;

        double scoreWhite = outcome == 1 ? 1.0 : outcome == 0 ? 0.5 : 0.0;
        double scoreBlack = 1.0 - scoreWhite;

        int deltaWhite = (int) Math.round(K * (scoreWhite - expectedWhite));
        int deltaBlack = (int) Math.round(K * (scoreBlack - expectedBlack));
        return new EloDelta(deltaWhite, deltaBlack);
    }

    private double expected(int playerElo, int opponentElo) {
        return 1.0 / (1.0 + Math.pow(10.0, (opponentElo - playerElo) / 400.0));
    }
}
