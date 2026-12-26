package com.home;

/** A lamp. The level goes from 0, off, to 100. */
public class Light {

    private final String name;
    private int level = 0;

    public Light(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    public int level() {
        return level;
    }

    public boolean isOn() {
        return level > 0;
    }

    public void setLevel(int level) {
        if (level < 0 || level > 100) {
            throw new IllegalArgumentException("The level goes from 0 to 100");
        }
        this.level = level;
    }
}
