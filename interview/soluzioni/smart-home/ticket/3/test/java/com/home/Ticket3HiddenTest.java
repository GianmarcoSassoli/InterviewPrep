package com.home;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket3HiddenTest {

    private final SmartHome home = new SmartHome();

    @BeforeEach
    void livingRoom() {
        home.addLight("Ceiling");
        home.addLight("Sofa");
        home.addLight("Table");
        home.addScene("Movie", Map.of("Ceiling", 0, "Sofa", 10));
        home.addScene("Dinner", Map.of("Ceiling", 30, "Table", 100));
        home.onButton("Ceiling", 80);
        home.onButton("Sofa", 50);
    }

    private void expect(int ceiling, int sofa, int table) {
        assertEquals(ceiling, home.levelOf("Ceiling"), "Ceiling");
        assertEquals(sofa, home.levelOf("Sofa"), "Sofa");
        assertEquals(table, home.levelOf("Table"), "Table");
    }

    @Test
    void pressingManyTimesIsLikePressingOnce() {
        home.startScene("Movie");
        home.startScene("Movie");
        home.startScene("Movie");
        expect(0, 10, 0);
        home.endScene();
        expect(80, 50, 0);
    }

    @Test
    void anotherSceneTakesThePlaceOfTheFirst() {
        home.startScene("Dinner");
        expect(30, 50, 100);
        home.startScene("Movie");
        expect(0, 10, 0);
        home.endScene();
        expect(80, 50, 0);
    }

    @Test
    void whatPeopleChangeDuringTheSceneStays() {
        home.startScene("Movie");
        home.onButton("Sofa", 0);
        home.endScene();
        expect(80, 0, 0);
    }

    @Test
    void endingTwiceChangesNothing() {
        home.startScene("Movie");
        home.endScene();
        home.onButton("Ceiling", 20);
        home.endScene();
        expect(20, 50, 0);
    }
}
