package com.league.dto;

import java.math.BigDecimal;

/** A team and how its season is going. */
public record TeamPage(Long id, String name, int played, BigDecimal goalsPerMatch, int longestUnbeatenRun) {
}
