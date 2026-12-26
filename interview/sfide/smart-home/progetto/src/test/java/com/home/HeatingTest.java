package com.home;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HeatingTest {

    private final SmartHome home = new SmartHome();

    @BeforeEach
    void livingRoom() {
        home.addHeating("Living room", 20);
    }

    @Test
    void aColdRoomIsHeated() {
        home.onTemperature("Living room", 17);
        assertTrue(home.isHeating("Living room"));

        home.onTemperature("Living room", 22);
        assertFalse(home.isHeating("Living room"));
    }

    @Test
    void theTargetCanChange() {
        home.onTemperature("Living room", 21);
        home.onTarget("Living room", 23);
        assertTrue(home.isHeating("Living room"));
    }

    @Test
    void anOpenWindowStopsTheHeating() {
        home.onTemperature("Living room", 17);
        home.onWindow("Living room", "Balcony", true);
        assertFalse(home.isHeating("Living room"));

        home.onWindow("Living room", "Balcony", false);
        assertTrue(home.isHeating("Living room"));
    }

    @Test
    void aRoomWithoutHeatingIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> home.onTemperature("Garden", 5));
    }
}
