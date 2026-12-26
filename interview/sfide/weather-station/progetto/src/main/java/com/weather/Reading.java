package com.weather;

import java.time.LocalDateTime;

/** What a sensor has measured, and when. */
public record Reading(String sensor, LocalDateTime time, double celsius) {}
