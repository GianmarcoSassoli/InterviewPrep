package com.bikes.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Where bikes are left. Every bike takes one place. */
@Entity
public class Station {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int places;

    /** How many bikes are here now. */
    private int parked;

    protected Station() {}

    public Station(String name, int places) {
        this.name = name;
        this.places = places;
    }

    public void bikeArrived() {
        parked++;
    }

    public void bikeLeft() {
        parked--;
    }

    public int freePlaces() {
        return places - parked;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
