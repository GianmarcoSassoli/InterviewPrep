package com.entry.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A seat near the stage. In each row the numbers start from 1. */
@Entity
@Table(name = "seats")
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seat_row")
    private String row;

    @Column(name = "seat_number")
    private int number;

    /** The group that sits here, null if the seat is free. */
    private String takenBy;

    protected Seat() {
    }

    public Seat(String row, int number, String takenBy) {
        this.row = row;
        this.number = number;
        this.takenBy = takenBy;
    }

    public Long getId() {
        return id;
    }

    public String getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }

    public String getTakenBy() {
        return takenBy;
    }

    public void setTakenBy(String takenBy) {
        this.takenBy = takenBy;
    }
}
