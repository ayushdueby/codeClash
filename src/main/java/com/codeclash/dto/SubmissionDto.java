package com.codeclash.dto;

import com.codeclash.domain.Submission;
import java.time.Instant;
import java.util.UUID;

public record SubmissionDto(
        UUID id,
        UUID matchId,
        UUID userId,
        String username,
        String code,
        String language,
        Instant submittedAt,
        Integer aiCorrectnessScore,
        Integer aiQualityScore,
        Integer aiTotalScore,
        String aiFeedback,
        String aiVerdict
) {
    public static SubmissionDto from(Submission s) {
        return new SubmissionDto(
                s.getId(),
                s.getMatch().getId(),
                s.getUser().getId(),
                s.getUser().getUsername(),
                s.getCode(),
                s.getLanguage(),
                s.getSubmittedAt(),
                s.getAiCorrectnessScore(),
                s.getAiQualityScore(),
                s.getAiTotalScore(),
                s.getAiFeedback(),
                s.getAiVerdict()
        );
    }
}
