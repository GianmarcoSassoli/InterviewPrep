package com.weather;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.OptionalDouble;

/** The average temperature of a day. */
public class DayAverage {

    private final History history;

    public DayAverage(History history) {
        this.history = history;
    }

    public OptionalDouble of(String sensor, LocalDate day) {
        LocalDateTime start = day.atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return history.of(sensor).subMap(start, end).values().stream()
                .mapToDouble(Double::doubleValue)
                .average();
    }
}
