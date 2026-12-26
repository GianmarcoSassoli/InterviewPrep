package com.search;

import java.util.HashSet;
import java.util.Set;

/** Something that people search. */
public class Phrase {

    private final String key;
    private final String text;
    private final Set<String> people = new HashSet<>();

    /** @param text how it was written the first time */
    public Phrase(String key, String text) {
        this.key = key;
        this.text = text;
    }

    public void searchedBy(String person) {
        people.add(person);
    }

    public int popularity() {
        return people.size();
    }

    public Set<String> people() {
        return people;
    }

    public String key() {
        return key;
    }

    public String text() {
        return text;
    }
}
