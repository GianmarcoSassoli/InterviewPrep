package com.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class Ticket3HiddenTest {

    private final TestClock clock = new TestClock();
    private final WeatherStation station = new WeatherStation(clock);

    private void reading(String sensor, String time, double celsius) {
        station.receive(sensor, LocalDateTime.parse("2026-03-10T" + time), celsius);
    }

    private void expect(double celsius) {
        assertEquals(celsius, station.temperature().orElseThrow(), 0.01);
    }

    @Test
    void aSilentSensorDoesNotCount() {
        reading("Lake", "09:00", 4);
        reading("Park", "11:50", 20);
        reading("Roof", "11:55", 22);
        expect(21);
    }

    @Test
    void aSensorCountsAgainWhenItComesBack() {
        reading("Lake", "11:50", 10);
        reading("Park", "11:50", 20);
        expect(15);
        clock.set("2026-03-10T13:00");
        assertTrue(station.temperature().isEmpty());
        reading("Lake", "13:00", 12);
        expect(12);
    }

    @Test
    void aLateReadingIsNotTheTemperatureOfNow() {
        reading("Park", "11:55", 20);
        reading("Park", "11:35", 11);
        expect(20);
        reading("Park", "08:00", 5);
        expect(20);
    }

    @Test
    void everySensorCountsOnce() {
        reading("Park", "11:40", 20);
        reading("Park", "11:45", 20);
        reading("Park", "11:50", 20);
        reading("Lake", "11:50", 10);
        expect(15);
    }
}
