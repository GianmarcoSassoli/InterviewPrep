package com.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class Ticket1HiddenTest {

    private static final LocalDate DAY = LocalDate.of(2026, 3, 9);

    private final WeatherStation station = new WeatherStation(new TestClock());

    private void reading(String time, double celsius) {
        station.receive("Park", LocalDateTime.parse(time), celsius);
    }

    private void expectAverage(double expected) {
        assertEquals(expected, station.averageOf("Park", DAY).orElseThrow(), 0.01);
    }

    @Test
    void manyReadingsInAShortTimeDoNotWeighMore() {
        reading("2026-03-09T00:00", 10);
        reading("2026-03-09T12:00", 30);
        reading("2026-03-09T12:02", 30);
        reading("2026-03-09T12:04", 30);
        reading("2026-03-09T12:06", 30);
        reading("2026-03-09T13:00", 10);
        expectAverage(10 + 20.0 / 24);
    }

    @Test
    void theLastReadingCountsUntilMidnight() {
        reading("2026-03-09T00:00", 10);
        reading("2026-03-09T06:00", 20);
        reading("2026-03-10T01:00", 50);
        expectAverage(17.5);
    }

    @Test
    void theNightBeginsWithTheReadingOfTheDayBefore() {
        reading("2026-03-08T10:00", 40);
        reading("2026-03-08T23:00", 4);
        reading("2026-03-09T12:00", 10);
        expectAverage(7);
    }

    @Test
    void withoutADayBeforeTheFirstReadingBegins() {
        reading("2026-03-09T12:00", 10);
        reading("2026-03-09T18:00", 20);
        expectAverage(15);
    }

    @Test
    void aDayWithoutReadingsHasNoAverageEvenIfTheDayBeforeHad() {
        reading("2026-03-08T10:00", 40);
        assertTrue(station.averageOf("Park", DAY).isEmpty());
    }
}
