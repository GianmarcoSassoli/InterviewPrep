package com.search;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class Ticket1HiddenTest {

    private final SearchBox box = new SearchBox();

    private void searched(String text, int people) {
        for (int i = 1; i <= people; i++) {
            box.searched("person" + i, text);
        }
    }

    @Test
    void whatBecomesPopularGoesUp() {
        searched("park closed", 2);
        searched("park map", 1);
        searched("parking", 1);
        assertEquals(List.of("park closed", "park map", "parking"), box.suggestions("park"));
        searched("parking", 5);
        assertEquals(List.of("parking", "park closed", "park map"), box.suggestions("park"));
        assertEquals(List.of("parking", "park closed", "park map"), box.suggestions("p"));
        searched("park map", 4);
        assertEquals(List.of("parking", "park map", "park closed"), box.suggestions("p"));
    }

    @Test
    void onePersonCountsOnce() {
        for (int i = 0; i < 50; i++) {
            box.searched("Gino", "pizza Gino");
        }
        searched("pizza festival", 3);
        assertEquals(List.of("pizza festival", "pizza Gino"), box.suggestions("pizza"));
    }

    @Test
    void somethingNewCanEnterAFullList() {
        for (String name : List.of("a", "b", "c", "d", "e")) {
            searched("street " + name, 2);
        }
        searched("street food", 1);
        assertEquals(5, box.suggestions("street").size());
        assertEquals("street a", box.suggestions("street").getFirst());
        searched("street food", 6);
        assertEquals(
                List.of("street food", "street a", "street b", "street c", "street d"),
                box.suggestions("street"));
    }
}
