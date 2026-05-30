package com.codeclash.dto;

import com.codeclash.domain.Match;
import com.codeclash.domain.Problem;
import java.time.Instant;
import java.util.UUID;

public record MatchDto(
        UUID id,
        String status,
        UUID playerWhiteId,
        String playerWhiteUsername,
        UUID playerBlackId,
        String playerBlackUsername,
        UUID problemId,
        String problemTitle,
        String problemDifficulty,
        String problemStatement,
        String problemConstraints,
        String starterCodeJava,
        Instant startedAt,
        Instant endedAt,
        UUID winnerId,
        int eloDeltaWhite,
        int eloDeltaBlack
) {
    public static MatchDto from(Match m) {
        Problem p = m.getProblem();
        return new MatchDto(
                m.getId(),
                m.getStatus().name(),
                m.getPlayerWhite().getId(),
                m.getPlayerWhite().getUsername(),
                m.getPlayerBlack().getId(),
                m.getPlayerBlack().getUsername(),
                p.getId(),
                p.getTitle(),
                p.getDifficulty().name(),
                p.getStatementMarkdown(),
                p.getConstraints(),
                p.getStarterCodeJava(),
                m.getStartedAt(),
                m.getEndedAt(),
                m.getWinner() != null ? m.getWinner().getId() : null,
                m.getEloDeltaWhite(),
                m.getEloDeltaBlack()
        );
    }
}
