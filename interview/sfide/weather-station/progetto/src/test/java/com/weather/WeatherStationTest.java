package com.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class WeatherStationTest {

    private static final LocalDate YESTERDAY = LocalDate.of(2026, 3, 9);

    private final TestClock clock = new TestClock();
    private final WeatherStation station = new WeatherStation(clock);

    private void reading(String sensor, String time, double celsius) {
        station.receive(sensor, LocalDateTime.parse(time), celsius);
    }

    @Test
    void theAverageOfADay() {
        reading("Park", "2026-03-09T00:00", 8);
        reading("Park", "2026-03-09T06:00", 6);
        reading("Park", "2026-03-09T12:00", 16);
        reading("Park", "2026-03-09T18:00", 10);

        assertEquals(10, station.averageOf("Park", YESTERDAY).orElseThrow(), 0.01);
        assertEquals(
                "2026-03-09: average 10.0, lowest 6.0, highest 16.0",
                station.reportOf("Park", YESTERDAY));
    }

    @Test
    void aDayWithoutReadingsHasNoAverage() {
        assertTrue(station.averageOf("Park", YESTERDAY).isEmpty());
        assertEquals("2026-03-09: no data", station.reportOf("Park", YESTERDAY));
    }

    @Test
    void theHighestTemperature() {
        reading("Park", "2026-03-10T08:00", 9);
        reading("Park", "2026-03-10T10:00", 14.5);
        reading("Park", "2026-03-10T11:00", 12);
        reading("Lake", "2026-03-10T11:00", 20);

        assertEquals(14.5, station.highestOf("Park").orElseThrow());
        assertTrue(station.highestOf("Roof").isEmpty());
    }

    @Test
    void theTownIsTheAverageOfItsSensors() {
        reading("Park", "2026-03-10T11:50", 13);
        reading("Lake", "2026-03-10T11:55", 10);

        assertEquals(11.5, station.temperature().orElseThrow(), 0.01);
    }

    @Test
    void aReadingCannotComeFromTheFuture() {
        assertThrows(
                IllegalArgumentException.class, () -> reading("Park", "2026-03-10T12:01", 12));
    }

    @Test
    void visitorsCanReadFahrenheit() {
        assertEquals(68, Units.toFahrenheit(20));
        assertEquals(14, Units.toFahrenheit(-10));
    }
}
