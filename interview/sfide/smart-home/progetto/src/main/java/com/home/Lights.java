package com.home;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** All the lights of the house. */
public class Lights {

    private final Map<String, Light> lights = new LinkedHashMap<>();

    public Light add(String name) {
        Light light = new Light(name);
        if (lights.putIfAbsent(name, light) != null) {
            throw new IllegalArgumentException("There is already a light called " + name);
        }
        return light;
    }

    public Light get(String name) {
        Light light = lights.get(name);
        if (light == null) {
            throw new IllegalArgumentException("There is no light called " + name);
        }
        return light;
    }

    public Collection<Light> all() {
        return lights.values();
    }
}
