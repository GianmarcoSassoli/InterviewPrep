package com.weather;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Locale;
import java.util.OptionalDouble;

/** The line about a day that goes into the newspaper. */
public class DayReport {

    private final History history;
    private final DayAverage average;

    public DayReport(History history, DayAverage average) {
        this.history = history;
        this.average = average;
    }

    public String of(String sensor, LocalDate day) {
        OptionalDouble mean = average.of(sensor, day);
        if (mean.isEmpty()) {
            return day + ": no data";
        }
        Collection<Double> values = history.of(sensor)
                .subMap(day.atStartOfDay(), day.plusDays(1).atStartOfDay())
                .values();
        return String.format(Locale.ROOT, "%s: average %.1f, lowest %.1f, highest %.1f",
                day,
                mean.getAsDouble(),
                values.stream().mapToDouble(Double::doubleValue).min().orElseThrow(),
                values.stream().mapToDouble(Double::doubleValue).max().orElseThrow());
    }
}
