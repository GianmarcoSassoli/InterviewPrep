package com.parking.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A parking space, for example C7: the seventh one in the zone for cars. */
@Entity
@Table(name = "spots")
public class Spot {

    /** What is painted on the ground. */
    @Id
    private String code;

    @Enumerated(EnumType.STRING)
    private VehicleKind kind;

    private int number;
    private boolean taken;

    protected Spot() {
    }

    public Spot(String code, VehicleKind kind, int number) {
        this.code = code;
        this.kind = kind;
        this.number = number;
    }

    public String getCode() {
        return code;
    }

    public VehicleKind getKind() {
        return kind;
    }

    public int getNumber() {
        return number;
    }

    public boolean isTaken() {
        return taken;
    }

    public void setTaken(boolean taken) {
        this.taken = taken;
    }
}
