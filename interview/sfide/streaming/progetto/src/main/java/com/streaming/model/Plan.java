package com.streaming.model;

/** From the smallest to the biggest. */
public enum Plan {
    BASIC(600, 1),
    STANDARD(1200, 2),
    FAMILY(1800, 4);

    private final int cents;
    private final int screens;

    Plan(int cents, int screens) {
        this.cents = cents;
        this.screens = screens;
    }

    /** The price of a month. */
    public int cents() {
        return cents;
    }

    /** How many screens can watch at the same time. */
    public int screens() {
        return screens;
    }

    public boolean isBiggerThan(Plan other) {
        return compareTo(other) > 0;
    }
}
