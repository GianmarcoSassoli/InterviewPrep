package com.weather;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;

/** The highest temperature of the last 24 hours. */
public class Highs {

    private static final int HOURS = 24;

    private final Map<String, Reading> highs = new HashMap<>();

    public void add(Reading reading) {
        Reading high = highs.get(reading.sensor());
        if (high == null
                || reading.celsius() >= high.celsius()
                || high.time().isBefore(reading.time().minusHours(HOURS))) {
            highs.put(reading.sensor(), reading);
        }
    }

    public OptionalDouble of(String sensor) {
        Reading high = highs.get(sensor);
        return high == null ? OptionalDouble.empty() : OptionalDouble.of(high.celsius());
    }
}
