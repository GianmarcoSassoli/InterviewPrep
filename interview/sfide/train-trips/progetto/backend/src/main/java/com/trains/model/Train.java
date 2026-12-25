package com.trains.model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "trains")
public class Train {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int seats;

    /** The days on which it starts. */
    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<DayOfWeek> days;

    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn
    private List<Stop> stops;

    protected Train() {
    }

    public Train(String name, int seats, Set<DayOfWeek> days, List<Stop> stops) {
        this.name = name;
        this.seats = seats;
        this.days = days;
        this.stops = stops;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getSeats() {
        return seats;
    }

    public Set<DayOfWeek> getDays() {
        return days;
    }

    public List<Stop> getStops() {
        return stops;
    }
}
