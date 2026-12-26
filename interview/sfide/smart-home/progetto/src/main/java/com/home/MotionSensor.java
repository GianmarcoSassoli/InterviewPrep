package com.home;

import java.time.Duration;

/** A sensor that turns on a light when it sees somebody, and for how long. */
public record MotionSensor(String place, Light light, Duration time) {}
