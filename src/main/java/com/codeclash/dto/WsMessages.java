package com.codeclash.dto;

import java.util.UUID;

/**
 * WebSocket payload records sent over STOMP to clients.
 */
public class WsMessages {

    public record MatchFoundMessage(
            MatchDto match,
            String opponentUsername,
            long deadlineEpochMs
    ) {}

    public record MatchStateMessage(
            UUID matchId,
            String status,
            String event,  // e.g. OPPONENT_SUBMITTED, JUDGING, RESULT
            MatchResultMessage result  // non-null only when status=COMPLETE
    ) {}

    public record MatchResultMessage(
            UUID winnerId,
            String winnerUsername,
            int eloDeltaWhite,
            int eloDeltaBlack,
            SubmissionDto whiteSubmission,
            SubmissionDto blackSubmission
    ) {}

    public record QueueStatusMessage(int playersInQueue) {}

    public record SubmitRequest(String code) {}
}
