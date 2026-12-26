package com.search;

/** Something that people search. */
public class Phrase {

    private final String key;
    private final String text;
    private int searches = 0;

    /** @param text how it was written the first time */
    public Phrase(String key, String text) {
        this.key = key;
        this.text = text;
    }

    public void searched() {
        searches++;
    }

    public int popularity() {
        return searches;
    }

    public String key() {
        return key;
    }

    public String text() {
        return text;
    }
}
