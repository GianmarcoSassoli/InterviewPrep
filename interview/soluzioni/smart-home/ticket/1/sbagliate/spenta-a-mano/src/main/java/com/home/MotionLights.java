package com.home;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Turns on the lights where people are, and turns them off after a while. */
public class MotionLights {

    private final Map<String, MotionSensor> sensors = new HashMap<>();
    private final List<Countdown> countdowns = new ArrayList<>();

    public void add(MotionSensor sensor) {
        sensors.put(sensor.place(), sensor);
    }

    public void onMotion(String place, LocalDateTime now) {
        MotionSensor sensor = sensors.get(place);
        if (sensor == null) {
            return;
        }
        Light light = sensor.light();
        if (light.isOn() && !isCounting(light)) {
            return; // somebody has turned it on by hand
        }
        boolean wasOn = light.isOn();
        light.setLevel(100);
        if (wasOn) {
            stopCounting(light);
        }
        countdowns.add(new Countdown(light, now.plus(sensor.time())));
    }

    /** Turns off the lights whose time is over. */
    public void onMinute(LocalDateTime now) {
        for (Countdown countdown : List.copyOf(countdowns)) {
            if (!now.isBefore(countdown.end())) {
                countdown.light().setLevel(0);
                countdowns.remove(countdown);
            }
        }
    }

    /** From now on the light stays as it is. */
    public void stopCounting(Light light) {
        countdowns.removeIf(countdown -> countdown.light().equals(light));
    }

    private boolean isCounting(Light light) {
        return countdowns.stream().anyMatch(countdown -> countdown.light().equals(light));
    }
}
