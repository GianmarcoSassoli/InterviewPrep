package com.shelter.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Somebody who comes to meet a pet. */
@Entity
@Table(name = "visits")
public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Pet pet;

    private String visitor;

    @Column(name = "visit_day")
    private LocalDate day;

    protected Visit() {
    }

    public Visit(Pet pet, String visitor, LocalDate day) {
        this.pet = pet;
        this.visitor = visitor;
        this.day = day;
    }

    public Long getId() {
        return id;
    }

    public Pet getPet() {
        return pet;
    }

    public String getVisitor() {
        return visitor;
    }

    public LocalDate getDay() {
        return day;
    }
}
