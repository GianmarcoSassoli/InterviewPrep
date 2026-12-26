package com.search;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class SearchBoxTest {

    private final SearchBox box = new SearchBox();

    /** Some different people search the same thing. */
    private void searched(String text, int people) {
        for (int i = 1; i <= people; i++) {
            box.searched("person" + i, text);
        }
    }

    @Test
    void suggestionsBeginWithWhatIsTyped() {
        searched("swimming pool", 1);
        searched("swim school", 1);
        searched("library", 1);

        assertEquals(List.of("swim school", "swimming pool"), box.suggestions("swim"));
        assertEquals(List.of("library"), box.suggestions("lib"));
        assertEquals(List.of(), box.suggestions("zoo"));
    }

    @Test
    void whatManyPeopleSearchComesFirst() {
        searched("bus tickets", 3);
        searched("bus map", 1);

        assertEquals(List.of("bus tickets", "bus map"), box.suggestions("bus"));
    }

    @Test
    void thereAreAtMostFiveSuggestions() {
        for (String day : List.of("a", "b", "c", "d", "e", "f")) {
            searched("market " + day, 1);
        }

        assertEquals(5, box.suggestions("market").size());
    }

    @Test
    void capitalLettersMakeNoDifference() {
        searched("Town Hall", 1);
        searched("town hall", 2);

        assertEquals(1, box.suggestions("town").size());
    }

    @Test
    void anEmptySearchDoesNotCount() {
        box.searched("person1", "  ");
        assertEquals(List.of(), box.suggestions(""));
    }

    @Test
    void aForbiddenPhraseIsNotSuggested() {
        searched("free money", 1);
        box.forbid("free money");
        searched("free money", 2);

        assertEquals(List.of(), box.suggestions("free money"));
    }
}
