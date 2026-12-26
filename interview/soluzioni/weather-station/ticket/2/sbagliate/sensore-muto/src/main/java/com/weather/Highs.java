package com.weather;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.OptionalDouble;

/** The highest temperature of the last 24 hours. */
public class Highs {

    private static final int HOURS = 24;

    private final History history;
    private final Clock clock;

    public Highs(History history, Clock clock) {
        this.history = history;
        this.clock = clock;
    }

    public OptionalDouble of(String sensor) {
        if (history.of(sensor).isEmpty()) {
            return OptionalDouble.empty();
        }
        LocalDateTime now = history.of(sensor).lastKey();
        return history.of(sensor).subMap(now.minusHours(HOURS), true, now, true).values().stream()
                .mapToDouble(Double::doubleValue)
                .max();
    }
}
