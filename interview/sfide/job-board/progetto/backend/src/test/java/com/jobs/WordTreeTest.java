package com.jobs;

import static org.assertj.core.api.Assertions.assertThat;

import com.jobs.service.WordTree;
import org.junit.jupiter.api.Test;

class WordTreeTest {

    private final WordTree words = new WordTree();

    @Test
    void theWordsAreInAlphabeticalOrder() {
        words.add("driver");
        words.add("Developer");
        words.add("cook");

        assertThat(words.startingWith("D")).containsExactly("developer", "driver");
    }

    @Test
    void noWordHasThisBeginning() {
        words.add("cook");

        assertThat(words.startingWith("cookies")).isEmpty();
    }

    @Test
    void aWordCanBeTheBeginningOfAnotherOne() {
        words.add("java");
        words.add("javascript");

        assertThat(words.startingWith("jav")).containsExactly("java", "javascript");
    }
}
