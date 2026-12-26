package com.weather;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.OptionalDouble;

/** What the sensors and the website use. */
public class WeatherStation {

    private final Clock clock;
    private final History history = new History();
    private final DayAverage average = new DayAverage(history);
    private final Highs highs;
    private final CurrentWeather current;
    private final DayReport report = new DayReport(history, average);

    public WeatherStation(Clock clock) {
        this.clock = clock;
        this.highs = new Highs(history, clock);
        this.current = new CurrentWeather(history, clock);
    }

    /** A sensor sends what it has measured, sometimes with a delay. */
    public void receive(String sensor, LocalDateTime time, double celsius) {
        if (time.isAfter(LocalDateTime.now(clock))) {
            throw new IllegalArgumentException("This reading comes from the future");
        }
        Reading reading = new Reading(sensor, time, celsius);
        history.add(reading);
        current.add(reading);
    }

    /** The average temperature of a day that is over. */
    public OptionalDouble averageOf(String sensor, LocalDate day) {
        return average.of(sensor, day);
    }

    /** The highest temperature of the last 24 hours. */
    public OptionalDouble highestOf(String sensor) {
        return highs.of(sensor);
    }

    /** The temperature of the town now. */
    public OptionalDouble temperature() {
        return current.temperature();
    }

    public String reportOf(String sensor, LocalDate day) {
        return report.of(sensor, day);
    }
}
