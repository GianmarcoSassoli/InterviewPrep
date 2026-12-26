package com.search;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest {

    private final SearchBox box = new SearchBox();

    @Test
    void itDisappearsForEveryBeginning() {
        box.searched("Ada", "free money");
        box.searched("Ada", "free museum");
        box.forbid("free money");
        assertEquals(List.of("free museum"), box.suggestions(""));
        assertEquals(List.of("free museum"), box.suggestions("f"));
        assertEquals(List.of("free museum"), box.suggestions("free m"));
        assertEquals(List.of(), box.suggestions("free money"));
    }

    @Test
    void theNextOneTakesItsPlace() {
        for (String name : List.of("a", "b", "c", "d", "e", "f")) {
            box.searched("Ada", "shop " + name);
        }
        box.forbid("shop b");
        assertEquals(
                List.of("shop a", "shop c", "shop d", "shop e", "shop f"), box.suggestions("shop"));
    }

    @Test
    void itDoesNotComeBackWrittenInAnotherWay() {
        box.searched("Ada", "Free Money");
        box.forbid("free money");
        box.searched("Leo", "FREE MONEY");
        box.searched("Bea", " Free money ");
        box.searched("Bea", "free moneybox");
        assertEquals(List.of("free moneybox"), box.suggestions("free"));
    }

    @Test
    void longerPhrasesStay() {
        box.searched("Ada", "gun");
        box.searched("Ada", "gunther street");
        box.forbid("gun");
        assertEquals(List.of("gunther street"), box.suggestions("gun"));
        assertEquals(List.of("gunther street"), box.suggestions("gunt"));
    }
}
