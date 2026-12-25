package com.guesthouse.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int beds;

    /** Price of a normal night, in cents. */
    private int nightPrice;

    protected Room() {
    }

    public Room(String name, int beds, int nightPrice) {
        this.name = name;
        this.beds = beds;
        this.nightPrice = nightPrice;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBeds() {
        return beds;
    }

    public int getNightPrice() {
        return nightPrice;
    }
}
