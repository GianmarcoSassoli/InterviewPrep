package com.home;

import java.util.HashSet;
import java.util.Set;

/** What the house knows about the heating of a room. Temperatures are in degrees Celsius. */
public class RoomHeating {

    private double target;
    private double temperature = Double.NaN; // not measured yet
    private final Set<String> openWindows = new HashSet<>();
    private boolean on = false;

    public RoomHeating(double target) {
        this.target = target;
    }

    public double target() {
        return target;
    }

    public void setTarget(double target) {
        this.target = target;
    }

    public double temperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public boolean hasOpenWindow() {
        return !openWindows.isEmpty();
    }

    public void setWindow(String window, boolean open) {
        if (open) {
            openWindows.add(window);
        } else {
            openWindows.remove(window);
        }
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        this.on = on;
    }
}
