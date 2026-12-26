package com.home;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket1HiddenTest {

    private static final LocalDateTime START = LocalDateTime.of(2026, 3, 10, 20, 0);

    private final SmartHome home = new SmartHome();

    @BeforeEach
    void hall() {
        home.addLight("Hall");
        home.addLight("Stairs");
        home.addMotionSensor("Hall", "Hall", Duration.ofMinutes(5));
        home.addMotionSensor("Stairs", "Stairs", Duration.ofMinutes(5));
    }

    private void motion(int minute) {
        home.onMotion("Hall", START.plusMinutes(minute));
    }

    /** Lets the minutes go by, one at a time, and checks the light of the hall. */
    private void expect(int level, int fromMinute, int toMinute) {
        for (int minute = fromMinute; minute <= toMinute; minute++) {
            home.onMinute(START.plusMinutes(minute));
            assertEquals(level, home.levelOf("Hall"), "minute " + minute);
        }
    }

    @Test
    void theTimeStartsAgainWithEveryMotion() {
        motion(0);
        expect(100, 1, 3);
        motion(3);
        home.onMotion("Stairs", START.plusMinutes(3));
        motion(4);
        expect(100, 5, 8);
        expect(0, 9, 12);
    }

    @Test
    void aLightTurnedOnByHandStaysOn() {
        home.onButton("Hall", 60);
        motion(1);
        expect(60, 2, 30);
    }

    @Test
    void theButtonKeepsOnALightThatWasCounting() {
        motion(0);
        expect(100, 1, 2);
        home.onButton("Hall", 100);
        expect(100, 3, 30);
        home.onButton("Hall", 0);
        assertEquals(0, home.levelOf("Hall"));
    }

    @Test
    void afterTurningItOffTheNextMotionCountsFromTheStart() {
        motion(0);
        expect(100, 1, 1);
        home.onButton("Hall", 0);
        expect(0, 2, 2);
        motion(3);
        expect(100, 4, 7);
        expect(0, 8, 9);
    }
}
