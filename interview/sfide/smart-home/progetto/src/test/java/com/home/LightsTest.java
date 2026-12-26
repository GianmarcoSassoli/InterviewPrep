package com.home;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LightsTest {

    private static final LocalDateTime EVENING = LocalDateTime.of(2026, 3, 10, 20, 0);

    private final SmartHome home = new SmartHome();

    @BeforeEach
    void hall() {
        home.addLight("Hall");
        home.addMotionSensor("Hall", "Hall", Duration.ofMinutes(5));
    }

    @Test
    void aButtonSetsTheLevel() {
        home.onButton("Hall", 40);
        assertEquals(40, home.levelOf("Hall"));

        home.onButton("Hall", 0);
        assertEquals(0, home.levelOf("Hall"));
    }

    @Test
    void motionTurnsOnTheLightForAWhile() {
        home.onMotion("Hall", EVENING);
        home.onMinute(EVENING.plusMinutes(4));
        assertEquals(100, home.levelOf("Hall"));

        home.onMinute(EVENING.plusMinutes(5));
        assertEquals(0, home.levelOf("Hall"));
    }

    @Test
    void aPlaceWithoutSensorDoesNothing() {
        home.onMotion("Garden", EVENING);
        assertEquals(0, home.levelOf("Hall"));
    }

    @Test
    void theMeterCountsTheLevel() {
        home.addLight("Kitchen");
        home.onButton("Hall", 100);
        home.onButton("Kitchen", 50);

        assertEquals(12, home.powerOfLights());
    }

    @Test
    void mistakesAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> home.onButton("Hall", 101));
        assertThrows(IllegalArgumentException.class, () -> home.onButton("Attic", 10));
        assertThrows(IllegalArgumentException.class, () -> home.addLight("Hall"));
    }
}
