package com.codeclash.service.judge;

import com.codeclash.domain.Problem;
import com.codeclash.domain.Submission;

/**
 * Pluggable AI code judging interface.
 * Swap implementations via judge.provider property: grok | mock
 */
public interface CodeJudge {

    JudgeResult judge(Problem problem, Submission playerA, Submission playerB);

    record PlayerScore(int correctness, int quality, String feedback) {}

    record JudgeResult(
            PlayerScore playerA,
            PlayerScore playerB,
            Outcome winner,
            String reasoning
    ) {
        public enum Outcome { A, B, DRAW }

        public int totalScoreA() {
            return (int) Math.round(playerA.correctness() * 0.7 + playerA.quality() * 0.3);
        }

        public int totalScoreB() {
            return (int) Math.round(playerB.correctness() * 0.7 + playerB.quality() * 0.3);
        }
    }
}
