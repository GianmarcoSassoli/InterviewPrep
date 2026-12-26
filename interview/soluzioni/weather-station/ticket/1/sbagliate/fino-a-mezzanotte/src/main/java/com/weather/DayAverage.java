package com.weather;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.NavigableMap;
import java.util.OptionalDouble;
import java.util.TreeMap;

/** The average temperature of a day. */
public class DayAverage {

    private final History history;

    public DayAverage(History history) {
        this.history = history;
    }

    /** Every temperature counts for the time until the next one. */
    public OptionalDouble of(String sensor, LocalDate day) {
        LocalDateTime start = day.atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        NavigableMap<LocalDateTime, Double> all = history.of(sensor);
        NavigableMap<LocalDateTime, Double> ofDay = new TreeMap<>(all.subMap(start, true, end, false));
        if (ofDay.isEmpty()) {
            return OptionalDouble.empty();
        }
        Map.Entry<LocalDateTime, Double> dayBefore = all.lowerEntry(start);
        if (dayBefore != null) {
            ofDay.putIfAbsent(start, dayBefore.getValue());
        }
        double total = 0;
        LocalDateTime last = ofDay.lastKey();
        LocalDateTime until = ofDay.size() == 1 ? end : last;
        for (Map.Entry<LocalDateTime, Double> reading : ofDay.descendingMap().entrySet()) {
            total += reading.getValue() * seconds(reading.getKey(), until);
            until = reading.getKey();
        }
        return OptionalDouble.of(total / seconds(until, ofDay.size() == 1 ? end : last));
    }

    private static double seconds(LocalDateTime from, LocalDateTime to) {
        return Duration.between(from, to).toSeconds();
    }
}
