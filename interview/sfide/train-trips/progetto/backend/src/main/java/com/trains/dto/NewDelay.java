package com.trains.dto;

import java.time.LocalDate;

public record NewDelay(Long trainId, LocalDate day, String station, int minutes) {
}
