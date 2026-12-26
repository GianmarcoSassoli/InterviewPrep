package com.home;

import java.util.Map;

/** The level that some lights take together. */
public record Scene(String name, Map<String, Integer> levels) {}
