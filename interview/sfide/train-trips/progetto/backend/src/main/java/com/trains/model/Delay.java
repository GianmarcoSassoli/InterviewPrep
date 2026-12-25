package com.trains.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** The train on that day is late from a stop on, until another delay is written. */
@Entity
@Table(name = "delays")
public class Delay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long trainId;

    /** The day on which the train started. */
    @Column(name = "start_day")
    private LocalDate day;

    private int stop;
    private int minutes;

    protected Delay() {
    }

    public Delay(Long trainId, LocalDate day, int stop, int minutes) {
        this.trainId = trainId;
        this.day = day;
        this.stop = stop;
        this.minutes = minutes;
    }

    public Long getId() {
        return id;
    }

    public Long getTrainId() {
        return trainId;
    }

    public LocalDate getDay() {
        return day;
    }

    public int getStop() {
        return stop;
    }

    public int getMinutes() {
        return minutes;
    }
}
