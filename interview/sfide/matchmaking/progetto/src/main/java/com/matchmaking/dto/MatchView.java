package com.matchmaking.dto;

import com.matchmaking.model.Match;
import java.time.Instant;

/** A match as the app shows it. The winner is null while they are playing. */
public record MatchView(
        long id, String playerOne, String playerTwo, String winner, Instant startedAt) {

    public static MatchView of(Match match) {
        return new MatchView(
                match.getId(),
                match.getPlayerOne().getName(),
                match.getPlayerTwo().getName(),
                match.getWinner() == null ? null : match.getWinner().getName(),
                match.getStartedAt());
    }
}
