package com.entry.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Always in capital letters. */
    @Column(unique = true)
    private String code;

    private String holder;

    /** The day of the festival in which the ticket is valid. */
    private LocalDate validOn;

    protected Ticket() {
    }

    public Ticket(String code, String holder, LocalDate validOn) {
        this.code = code;
        this.holder = holder;
        this.validOn = validOn;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getHolder() {
        return holder;
    }

    public LocalDate getValidOn() {
        return validOn;
    }
}
