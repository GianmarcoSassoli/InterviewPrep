package com.trains.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** A seat between two stops of a train. */
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Train train;

    /** The day on which the train starts. */
    @Column(name = "start_day")
    private LocalDate day;

    private int fromStop;
    private int toStop;
    private String passenger;

    protected Ticket() {
    }

    public Ticket(Train train, LocalDate day, int fromStop, int toStop, String passenger) {
        this.train = train;
        this.day = day;
        this.fromStop = fromStop;
        this.toStop = toStop;
        this.passenger = passenger;
    }

    public Long getId() {
        return id;
    }

    public Train getTrain() {
        return train;
    }

    public LocalDate getDay() {
        return day;
    }

    public int getFromStop() {
        return fromStop;
    }

    public int getToStop() {
        return toStop;
    }

    public String getPassenger() {
        return passenger;
    }
}
