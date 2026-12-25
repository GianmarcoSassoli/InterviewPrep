package com.parking.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/** A vehicle in the car park, from the entrance to the exit. */
@Entity
@Table(name = "stays")
public class Stay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String plate;

    @Enumerated(EnumType.STRING)
    private VehicleKind kind;

    private boolean resident;

    @ManyToOne(optional = false)
    private Spot spot;

    private Instant enteredAt;

    /** Null while the vehicle is still inside. */
    private Instant leftAt;

    /** Null while the vehicle is still inside. */
    private BigDecimal paid;

    protected Stay() {
    }

    public Stay(String plate, VehicleKind kind, boolean resident, Spot spot, Instant enteredAt) {
        this.plate = plate;
        this.kind = kind;
        this.resident = resident;
        this.spot = spot;
        this.enteredAt = enteredAt;
    }

    public void close(Instant leftAt, BigDecimal paid) {
        this.leftAt = leftAt;
        this.paid = paid;
    }

    public Long getId() {
        return id;
    }

    public String getPlate() {
        return plate;
    }

    public VehicleKind getKind() {
        return kind;
    }

    public boolean isResident() {
        return resident;
    }

    public Spot getSpot() {
        return spot;
    }

    public Instant getEnteredAt() {
        return enteredAt;
    }

    public Instant getLeftAt() {
        return leftAt;
    }

    public BigDecimal getPaid() {
        return paid;
    }
}
