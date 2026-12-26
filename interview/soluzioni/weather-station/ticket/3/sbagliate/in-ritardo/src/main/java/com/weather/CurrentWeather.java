package com.weather;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;

/** The temperature of the town now: the average of what its sensors say. */
public class CurrentWeather {

    private static final int MINUTES = 30;

    private final History history;
    private final Clock clock;
    private final Map<String, Reading> last = new HashMap<>();

    public CurrentWeather(History history, Clock clock) {
        this.history = history;
        this.clock = clock;
    }

    public OptionalDouble temperature() {
        LocalDateTime limit = LocalDateTime.now(clock).minusMinutes(MINUTES);
        return last.values().stream()
                .filter(reading -> !reading.time().isBefore(limit))
                .mapToDouble(Reading::celsius)
                .average();
    }

    public void add(Reading reading) {
        last.put(reading.sensor(), reading);
    }
}
