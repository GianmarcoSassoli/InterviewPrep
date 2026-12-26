package com.home;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest {

    private final SmartHome home = new SmartHome();

    @BeforeEach
    void rooms() {
        home.addHeating("Living room", 20);
        home.addHeating("Bedroom", 18);
    }

    private void expect(boolean heating, double... temperatures) {
        for (double temperature : temperatures) {
            home.onTemperature("Living room", temperature);
            assertEquals(heating, home.isHeating("Living room"), temperature + " degrees");
        }
    }

    @Test
    void itChangesOnlyHalfADegreeAwayFromTheTarget() {
        expect(false, 19.9, 19.7);
        expect(true, 19.3, 19.6, 19.9, 20.0, 20.4);
        expect(false, 20.6, 20.4, 20.0, 19.6);
        expect(true, 19.4);
    }

    @Test
    void itWaitsUntilAllTheWindowsAreClosed() {
        expect(true, 15);
        home.onWindow("Living room", "Balcony", true);
        home.onWindow("Living room", "Garden", true);
        home.onWindow("Living room", "Balcony", false);
        assertEquals(false, home.isHeating("Living room"));
        home.onWindow("Living room", "Garden", false);
        assertEquals(true, home.isHeating("Living room"));
    }

    @Test
    void theTemperatureDoesNotStartItWithAWindowOpen() {
        home.onWindow("Living room", "Balcony", true);
        expect(false, 15, 14, 10);
        home.onWindow("Living room", "Balcony", true);
        home.onWindow("Living room", "Balcony", false);
        assertEquals(true, home.isHeating("Living room"));
    }

    @Test
    void windowsOfOtherRoomsDoNotMatter() {
        home.onTemperature("Bedroom", 10);
        expect(true, 15);
        home.onWindow("Bedroom", "Street", true);
        assertEquals(true, home.isHeating("Living room"));
        assertEquals(false, home.isHeating("Bedroom"));
    }
}
