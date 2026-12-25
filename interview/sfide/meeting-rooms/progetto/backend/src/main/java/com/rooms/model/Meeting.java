package com.rooms.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "meetings")
public class Meeting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Room room;

    private String title;
    private String organiser;
    private int people;
    private Instant startsAt;
    private Instant endsAt;

    /** The same for all the meetings of a weekly series, null for a single meeting. */
    private String series;

    protected Meeting() {
    }

    public Meeting(
            Room room,
            String title,
            String organiser,
            int people,
            Instant startsAt,
            Instant endsAt,
            String series) {
        this.room = room;
        this.title = title;
        this.organiser = organiser;
        this.people = people;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.series = series;
    }

    public Long getId() {
        return id;
    }

    public Room getRoom() {
        return room;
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

    public String getSeries() {
        return series;
    }
}
