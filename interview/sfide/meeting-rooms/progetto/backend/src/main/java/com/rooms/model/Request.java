package com.rooms.model;

import java.time.Instant;

/** Somebody who is waiting for a room. */
public class Request {

    /** Grows with every request, so it also tells who asked first. */
    private final long id;

    private final String title;
    private final String organiser;
    private final int people;
    private final Instant startsAt;
    private final Instant endsAt;
    private Priority priority;

    public Request(
            long id,
            String title,
            String organiser,
            int people,
            Instant startsAt,
            Instant endsAt,
            Priority priority) {
        this.id = id;
        this.title = title;
        this.organiser = organiser;
        this.people = people;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.priority = priority;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getOrganiser() {
        return organiser;
    }

    public int getPeople() {
        return people;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }
}
