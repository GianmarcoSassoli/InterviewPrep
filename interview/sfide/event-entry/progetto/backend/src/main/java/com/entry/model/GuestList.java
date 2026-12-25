package com.entry.model;

import java.util.List;

/** What was understood of a guest list, and the lines that were not. */
public record GuestList(List<Guest> guests, List<String> wrongLines) {

    /** A name and how many people come with it, the guest included. */
    public record Guest(String name, int people) {
    }
}
