package com.home;

/** Tells how much power the lights are using. */
public class PowerMeter {

    private static final int WATTS = 8;

    private final Lights lights;

    public PowerMeter(Lights lights) {
        this.lights = lights;
    }

    /** In watts. A light at half level uses half the power. */
    public double now() {
        return lights.all().stream().mapToDouble(light -> WATTS * light.level() / 100.0).sum();
    }
}
