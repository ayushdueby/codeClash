package com.codeclash.dto;

import com.codeclash.domain.User;
import java.time.Instant;
import java.util.UUID;

public record UserDto(
        UUID id,
        String username,
        int elo,
        int gamesPlayed,
        int wins,
        int losses,
        int draws,
        Instant createdAt
) {
    public static UserDto from(User u) {
        return new UserDto(u.getId(), u.getUsername(), u.getElo(),
                u.getGamesPlayed(), u.getWins(), u.getLosses(), u.getDraws(), u.getCreatedAt());
    }
}
