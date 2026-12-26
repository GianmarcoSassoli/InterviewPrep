package com.home;

import java.util.HashMap;
import java.util.Map;

/** Decides when to heat each room. */
public class HeatingControl {

    /** How far from the target a room can go before the heating changes. */
    private static final double MARGIN = 0.5;

    private final Map<String, RoomHeating> rooms = new HashMap<>();

    public void add(String room, double target) {
        rooms.put(room, new RoomHeating(target));
    }

    public void onTarget(String room, double target) {
        RoomHeating heating = get(room);
        heating.setTarget(target);
        decide(heating);
    }

    public void onTemperature(String room, double temperature) {
        RoomHeating heating = get(room);
        heating.setTemperature(temperature);
        if (temperature < heating.target() - MARGIN) {
            heating.setOn(true);
        } else {
            decide(heating);
        }
    }

    public void onWindow(String room, String window, boolean open) {
        RoomHeating heating = get(room);
        heating.setWindow(window, open);
        decide(heating);
    }

    public boolean isOn(String room) {
        return get(room).isOn();
    }

    private void decide(RoomHeating heating) {
        if (heating.hasOpenWindow()) {
            heating.setOn(false);
        } else if (heating.temperature() < heating.target() - MARGIN) {
            heating.setOn(true);
        } else if (heating.temperature() > heating.target() + MARGIN) {
            heating.setOn(false);
        }
    }

    private RoomHeating get(String room) {
        RoomHeating heating = rooms.get(room);
        if (heating == null) {
            throw new IllegalArgumentException("There is no heating in " + room);
        }
        return heating;
    }
}
