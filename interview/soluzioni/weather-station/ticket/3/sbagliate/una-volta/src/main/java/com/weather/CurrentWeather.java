package com.weather;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.OptionalDouble;

/** The temperature of the town now: the average of what its sensors say. */
public class CurrentWeather {

    private static final int MINUTES = 30;

    private final History history;
    private final Clock clock;

    public CurrentWeather(History history, Clock clock) {
        this.history = history;
        this.clock = clock;
    }

    public OptionalDouble temperature() {
        LocalDateTime limit = LocalDateTime.now(clock).minusMinutes(MINUTES);
        return history.sensors().stream()
                .flatMap(sensor -> history.of(sensor).tailMap(limit, true).entrySet().stream())
                .mapToDouble(Map.Entry::getValue)
                .average();
    }
}
