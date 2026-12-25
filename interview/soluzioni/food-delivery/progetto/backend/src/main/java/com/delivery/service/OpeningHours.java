package com.delivery.service;

import java.time.LocalTime;
import java.util.List;
import org.springframework.stereotype.Component;

/** The restaurant is open for lunch and for dinner. */
@Component
public class OpeningHours {

    private static final List<Shift> SHIFTS = List.of(
            new Shift(LocalTime.of(12, 0), LocalTime.of(14, 30)),
            new Shift(LocalTime.of(18, 0), LocalTime.of(1, 0)));

    public boolean isOpen(LocalTime time) {
        return SHIFTS.stream().anyMatch(shift -> shift.contains(time));
    }

    private record Shift(LocalTime from, LocalTime to) {

        boolean contains(LocalTime time) {
            if (from.isBefore(to)) {
                return !time.isBefore(from) && time.isBefore(to);
            }
            return !time.isBefore(from) || time.isBefore(to);
        }
    }
}
