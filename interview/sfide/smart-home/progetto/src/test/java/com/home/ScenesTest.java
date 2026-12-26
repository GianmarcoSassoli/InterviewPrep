package com.home;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ScenesTest {

    private final SmartHome home = new SmartHome();

    @BeforeEach
    void movie() {
        home.addLight("Ceiling");
        home.addLight("Sofa");
        home.addScene("Movie", Map.of("Ceiling", 0, "Sofa", 10));
        home.onButton("Ceiling", 80);
    }

    @Test
    void aSceneSetsItsLights() {
        home.startScene("Movie");

        assertEquals(0, home.levelOf("Ceiling"));
        assertEquals(10, home.levelOf("Sofa"));
    }

    @Test
    void afterTheSceneTheLightsGoBack() {
        home.startScene("Movie");
        home.endScene();

        assertEquals(80, home.levelOf("Ceiling"));
        assertEquals(0, home.levelOf("Sofa"));
    }

    @Test
    void onlyKnownScenesStart() {
        assertThrows(IllegalArgumentException.class, () -> home.startScene("Party"));
    }
}
