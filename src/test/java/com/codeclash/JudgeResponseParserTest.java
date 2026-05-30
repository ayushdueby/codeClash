package com.codeclash;

import com.codeclash.domain.Problem;
import com.codeclash.domain.Submission;
import com.codeclash.service.judge.CodeJudge;
import com.codeclash.service.judge.MockCodeJudge;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

class JudgeResponseParserTest {

    @Test
    void mockJudge_returnsValidResult() {
        MockCodeJudge judge = new MockCodeJudge();

        Problem problem = new Problem();
        Submission subA = makeSubmission("public int twoSum() { return new int[]{0,1}; }");
        Submission subB = makeSubmission("int[] result = new int[2]; result[0]=0; result[1]=1; return result;");

        CodeJudge.JudgeResult result = judge.judge(problem, subA, subB);

        assertThat(result).isNotNull();
        assertThat(result.winner()).isNotNull();
        assertThat(result.playerA().correctness()).isBetween(0, 100);
        assertThat(result.playerA().quality()).isBetween(0, 100);
        assertThat(result.playerB().correctness()).isBetween(0, 100);
        assertThat(result.playerB().quality()).isBetween(0, 100);
        assertThat(result.totalScoreA()).isBetween(0, 100);
        assertThat(result.totalScoreB()).isBetween(0, 100);
    }

    @Test
    void mockJudge_emptyCodeVsRealCode_realCodeWins() {
        MockCodeJudge judge = new MockCodeJudge();
        Problem problem = new Problem();

        Submission empty = makeSubmission("");
        Submission real = makeSubmission("public int[] twoSum(int[] nums, int target) { Map<Integer,Integer> map = new HashMap<>(); for (int i=0;i<nums.length;i++) { int comp=target-nums[i]; if (map.containsKey(comp)) return new int[]{map.get(comp),i}; map.put(nums[i],i); } return new int[]{}; }");

        CodeJudge.JudgeResult result = judge.judge(problem, empty, real);
        assertThat(result.winner()).isEqualTo(CodeJudge.JudgeResult.Outcome.B);
    }

    @Test
    void totalScore_weightedCorrectly() {
        // totalScore = correctness*0.7 + quality*0.3
        var score = new CodeJudge.PlayerScore(100, 100, "perfect");
        var result = new CodeJudge.JudgeResult(score, score, CodeJudge.JudgeResult.Outcome.DRAW, "");
        assertThat(result.totalScoreA()).isEqualTo(100);
    }

    @Test
    void totalScore_partialScores() {
        var score = new CodeJudge.PlayerScore(70, 60, "partial");
        var result = new CodeJudge.JudgeResult(score, score, CodeJudge.JudgeResult.Outcome.DRAW, "");
        // 70*0.7 + 60*0.3 = 49 + 18 = 67
        assertThat(result.totalScoreA()).isEqualTo(67);
    }

    private Submission makeSubmission(String code) {
        // Use reflection-free construction; Submission has a no-arg + setters but we use the convenience constructor
        Submission s = new Submission();
        // Access via the public constructor that takes match+user+code — but those are nullable in tests
        // Use field injection via a test-only approach: just call the 3-arg constructor with nulls
        return new Submission(null, null, code);
    }
}
