package com.search;

import java.util.HashSet;
import java.util.Set;

/** What the staff does not want to see among the suggestions. */
public class ForbiddenPhrases {

    private final Set<String> forbidden = new HashSet<>();

    public void add(String text) {
        forbidden.add(TextKey.of(text));
    }

    public boolean contains(String text) {
        return forbidden.contains(TextKey.of(text));
    }
}
