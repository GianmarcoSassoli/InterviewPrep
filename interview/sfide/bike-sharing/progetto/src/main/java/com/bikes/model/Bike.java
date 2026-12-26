package com.bikes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class Bike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    /** Null while somebody is riding it, or while it is in the workshop. */
    @ManyToOne
    private Station station;

    private boolean broken;
    private String reservedBy;
    private LocalDateTime reservedUntil;

    protected Bike() {}

    /** A new bike starts from the workshop. */
    public Bike(String code) {
        this.code = code;
    }

    public boolean isReserved() {
        return reservedBy != null;
    }

    /** At a station, in order, and not kept for anybody. */
    public boolean isAvailable() {
        return station != null && !broken && !isReserved();
    }

    public void reserve(String customer, LocalDateTime until) {
        reservedBy = customer;
        reservedUntil = until;
    }

    public void cancelReservation() {
        reservedBy = null;
        reservedUntil = null;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public Station getStation() {
        return station;
    }

    public void setStation(Station station) {
        this.station = station;
    }

    public boolean isBroken() {
        return broken;
    }

    public void setBroken(boolean broken) {
        this.broken = broken;
    }

    public String getReservedBy() {
        return reservedBy;
    }

    public LocalDateTime getReservedUntil() {
        return reservedUntil;
    }
}
