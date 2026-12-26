package com.bikes.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A bike used by a customer. Until it ends, the end and the price are missing. */
@Entity
public class Ride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customer;

    @ManyToOne(optional = false)
    private Bike bike;

    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private Integer cents;

    protected Ride() {}

    public Ride(String customer, Bike bike, LocalDateTime startedAt) {
        this.customer = customer;
        this.bike = bike;
        this.startedAt = startedAt;
    }

    public void end(LocalDateTime endedAt, int cents) {
        this.endedAt = endedAt;
        this.cents = cents;
    }

    public LocalDate day() {
        return startedAt.toLocalDate();
    }

    public boolean isOver() {
        return endedAt != null;
    }

    public Long getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public Bike getBike() {
        return bike;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public LocalDateTime getEndedAt() {
        return endedAt;
    }

    public Integer getCents() {
        return cents;
    }
}
