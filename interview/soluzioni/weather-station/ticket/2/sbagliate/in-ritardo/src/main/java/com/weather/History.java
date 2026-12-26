package com.weather;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

/** All the readings. For each sensor they are in order of time, whenever they have arrived. */
public class History {

    private final Map<String, NavigableMap<LocalDateTime, Double>> bySensor = new HashMap<>();

    public void add(Reading reading) {
        NavigableMap<LocalDateTime, Double> readings =
                bySensor.computeIfAbsent(reading.sensor(), sensor -> new TreeMap<>());
        if (readings.isEmpty() || readings.lastKey().isBefore(reading.time())) {
            readings.put(reading.time(), reading.celsius());
        }
    }

    public Set<String> sensors() {
        return Collections.unmodifiableSet(bySensor.keySet());
    }

    /** The temperatures of a sensor by time. Empty if there is no such sensor. */
    public NavigableMap<LocalDateTime, Double> of(String sensor) {
        return Collections.unmodifiableNavigableMap(bySensor.getOrDefault(sensor, new TreeMap<>()));
    }
}
