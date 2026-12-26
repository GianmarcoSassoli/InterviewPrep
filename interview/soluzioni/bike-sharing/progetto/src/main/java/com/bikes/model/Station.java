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

    protected Station() {}

    public Station(String name, int places) {
        this.name = name;
        this.places = places;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPlaces() {
        return places;
    }
}
