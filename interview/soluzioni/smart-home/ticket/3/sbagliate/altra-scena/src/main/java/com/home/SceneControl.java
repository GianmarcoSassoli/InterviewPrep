package com.home;

import java.util.HashMap;
import java.util.Map;

/** Starts a scene and, when it ends, puts the lights back. */
public class SceneControl {

    private final Lights lights;
    private final Map<String, Scene> scenes = new HashMap<>();

    /** The levels to go back to. */
    private final Map<Light, Integer> before = new HashMap<>();
    private Scene current = null;

    public SceneControl(Lights lights) {
        this.lights = lights;
    }

    public void add(Scene scene) {
        scenes.put(scene.name(), scene);
    }

    public void start(String name) {
        Scene scene = scenes.get(name);
        if (scene == null) {
            throw new IllegalArgumentException("There is no scene called " + name);
        }
        if (scene == current) {
            end();
        }
        scene.levels().forEach((lightName, level) -> {
            Light light = lights.get(lightName);
            before.put(light, light.level());
            light.setLevel(level);
        });
        current = scene;
    }

    public void end() {
        if (current == null) {
            return;
        }
        before.forEach((light, level) -> {
            Integer chosen = current.levels().get(light.name());
            boolean untouched = chosen == null || light.level() == chosen;
            if (untouched) {
                light.setLevel(level);
            }
        });
        before.clear();
        current = null;
    }
}
