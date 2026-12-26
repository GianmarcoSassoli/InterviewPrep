package com.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest {

    private final TestClock clock = new TestClock();
    private final WeatherStation station = new WeatherStation(clock);

    private void reading(String time, double celsius) {
        if (LocalDateTime.parse(time).isAfter(LocalDateTime.now(clock))) {
            clock.set(time);
        }
        station.receive("Park", LocalDateTime.parse(time), celsius);
    }

    private void expectHighest(double celsius) {
        assertEquals(celsius, station.highestOf("Park").orElseThrow());
    }

    @Test
    void afterADayTheSecondHighestTakesItsPlace() {
        reading("2026-03-10T14:00", 31);
        reading("2026-03-10T18:00", 24);
        reading("2026-03-10T20:00", 27);
        reading("2026-03-11T08:00", 12);
        expectHighest(31);
        reading("2026-03-11T15:00", 13);
        expectHighest(27);
        reading("2026-03-11T21:00", 11);
        expectHighest(13);
    }

    @Test
    void itGoesAwayAlsoWhenTheSensorIsSilent() {
        reading("2026-03-10T14:00", 31);
        reading("2026-03-10T18:00", 24);
        clock.set("2026-03-11T15:00");
        expectHighest(24);
        clock.set("2026-03-11T19:00");
        assertTrue(station.highestOf("Park").isEmpty());
    }

    @Test
    void aLateReadingCounts() {
        reading("2026-03-10T14:00", 20);
        reading("2026-03-10T18:00", 15);
        reading("2026-03-10T16:00", 25);
        expectHighest(25);
        reading("2026-03-09T10:00", 40);
        expectHighest(25);
    }
}
