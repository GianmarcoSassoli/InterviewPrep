package com.home;

import java.time.LocalDateTime;

/** A light that will be turned off. */
public record Countdown(Light light, LocalDateTime end) {}
