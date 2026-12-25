package com.entry.service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** A day of the festival goes from 6 in the morning to 6 in the morning of the day after. */
public final class FestivalDay {

    private static final int FIRST_HOUR = 6;

    private FestivalDay() {
    }

    public static LocalDate of(LocalDateTime moment) {
        return moment.minusHours(FIRST_HOUR).toLocalDate();
    }

    public static LocalDateTime startOf(LocalDate day) {
        return day.atTime(FIRST_HOUR, 0);
    }
}
