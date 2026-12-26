package com.weather;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalDouble;

/** The temperature of the town now: the average of what its sensors say. */
public class CurrentWeather {

    private final Map<String, Reading> last = new HashMap<>();

    public void add(Reading reading) {
        last.put(reading.sensor(), reading);
    }

    public OptionalDouble temperature() {
        return last.values().stream().mapToDouble(Reading::celsius).average();
    }
}
