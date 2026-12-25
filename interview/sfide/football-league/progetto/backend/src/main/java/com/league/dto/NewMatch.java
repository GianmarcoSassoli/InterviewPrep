package com.league.dto;

import java.time.LocalDate;

public record NewMatch(Long homeId, Long awayId, LocalDate day) {
}
