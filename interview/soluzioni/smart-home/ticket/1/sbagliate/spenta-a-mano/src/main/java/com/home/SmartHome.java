package com.home;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

/** Receives what happens in the house and passes it to the right part. */
public class SmartHome {

    private final Lights lights = new Lights();
    private final MotionLights motionLights = new MotionLights();
    private final HeatingControl heating = new HeatingControl();
    private final SceneControl scenes = new SceneControl(lights);
    private final PowerMeter meter = new PowerMeter(lights);

    // Setting up the house

    public void addLight(String name) {
        lights.add(name);
    }

    public void addMotionSensor(String place, String light, Duration time) {
        motionLights.add(new MotionSensor(place, lights.get(light), time));
    }

    public void addHeating(String room, double target) {
        heating.add(room, target);
    }

    public void addScene(String name, Map<String, Integer> levels) {
        scenes.add(new Scene(name, levels));
    }

    // What happens

    /** Somebody uses the button of a light. Level 0 turns it off. */
    public void onButton(String light, int level) {
        lights.get(light).setLevel(level);
        if (level > 0) {
            motionLights.stopCounting(lights.get(light));
        }
    }

    public void onMotion(String place, LocalDateTime now) {
        motionLights.onMotion(place, now);
    }

    public void onTemperature(String room, double temperature) {
        heating.onTemperature(room, temperature);
    }

    public void onTarget(String room, double target) {
        heating.onTarget(room, target);
    }

    public void onWindow(String room, String window, boolean open) {
        heating.onWindow(room, window, open);
    }

    public void startScene(String name) {
        scenes.start(name);
    }

    public void endScene() {
        scenes.end();
    }

    /** Runs every minute. */
    public void onMinute(LocalDateTime now) {
        motionLights.onMinute(now);
    }

    // How the house is now

    public int levelOf(String light) {
        return lights.get(light).level();
    }

    public boolean isHeating(String room) {
        return heating.isOn(room);
    }

    public double powerOfLights() {
        return meter.now();
    }
}
