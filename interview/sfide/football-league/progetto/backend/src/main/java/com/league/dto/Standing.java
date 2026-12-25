package com.league.dto;

/** A line of the table. */
public record Standing(
        int position,
        String team,
        int played,
        int won,
        int drawn,
        int lost,
        int scored,
        int conceded,
        int points) {
}
