package com.league.dto;

import java.time.LocalDate;

public record MatchView(
        Long id,
        LocalDate day,
        String home,
        String away,
        Integer homeGoals,
        Integer awayGoals) {
}
