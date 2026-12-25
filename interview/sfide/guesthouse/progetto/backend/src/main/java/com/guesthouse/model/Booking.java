package com.guesthouse.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Room room;

    private String guest;
    private int people;
    private LocalDate arrival;
    private LocalDate departure;

    /** For the whole stay, in cents. */
    private int price;

    private boolean cancelled;

    protected Booking() {
    }

    public Booking(Room room, String guest, int people, StayDates dates, int price) {
        this.room = room;
        this.guest = guest;
        this.people = people;
        move(dates, price);
    }

    public void move(StayDates dates, int newPrice) {
        this.arrival = dates.arrival();
        this.departure = dates.departure();
        this.price = newPrice;
    }

    public void cancel() {
        this.cancelled = true;
    }

    public StayDates dates() {
        return new StayDates(arrival, departure);
    }

    public Long getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public String getGuest() {
        return guest;
    }

    public int getPeople() {
        return people;
    }

    public int getPrice() {
        return price;
    }

    public boolean isCancelled() {
        return cancelled;
    }
}
