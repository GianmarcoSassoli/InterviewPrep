package com.search;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class RecentSearchesTest {

    private final SearchBox box = new SearchBox();

    @Test
    void everybodySeesTheirLastThreeSearches() {
        for (String text : List.of("bus", "pool", "school", "bus", "museum")) {
            box.searched("Ada", text);
        }

        assertEquals(List.of("museum", "bus", "school"), box.recentOf("Ada"));
        assertEquals(List.of(), box.recentOf("Leo"));
    }
}
