package com.search;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class Ticket3HiddenTest {

    private final SearchBox box = new SearchBox();

    @Test
    void accentsMakeNoDifference() {
        box.searched("Ada", "Café Zoë");
        box.searched("Leo", "cafe zoe");
        assertEquals(List.of("Café Zoë"), box.suggestions("cafe"));
        assertEquals(List.of("Café Zoë"), box.suggestions("café z"));
        assertEquals(List.of("Café Zoë"), box.suggestions("cafe zoe"));
    }

    @Test
    void spacesMakeNoDifference() {
        box.searched("Ada", "night  bus");
        box.searched("Leo", " night bus ");
        assertEquals(1, box.suggestions("night").size());
        assertEquals(1, box.suggestions("night b").size());
        assertEquals(1, box.suggestions("  night   bu").size());
    }

    @Test
    void capitalLettersCanBeTyped() {
        box.searched("Ada", "museum");
        assertEquals(List.of("museum"), box.suggestions("Mus"));
        assertEquals(List.of("museum"), box.suggestions("MUSEUM"));
    }

    @Test
    void theFirstWayOfWritingIsShown() {
        box.searched("Ada", "City Run");
        box.searched("Leo", "CITY RUN");
        box.searched("Bea", "city run");
        assertEquals(List.of("City Run"), box.suggestions("ci"));
    }
}
