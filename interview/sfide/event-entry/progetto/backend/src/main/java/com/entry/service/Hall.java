package com.entry.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Counts the people inside. All the doors ask it for a place before letting somebody in. */
@Component
public class Hall {

    private final int places;
    private volatile int inside;

    public Hall(@Value("${entry.places}") int places) {
        this.places = places;
    }

    /** Takes a place, or returns false if the hall is full. */
    public boolean takePlace() {
        if (inside == places) {
            return false;
        }
        inside++;
        return true;
    }

    public void freePlace() {
        inside--;
    }

    public void empty() {
        inside = 0;
    }

    public int inside() {
        return inside;
    }

    public int places() {
        return places;
    }
}
