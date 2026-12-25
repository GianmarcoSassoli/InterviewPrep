package com.entry.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** A person who came in with a ticket. */
@Entity
@Table(name = "entries")
public class Entry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String ticketCode;

    private String holder;

    /** The day of the festival, which is not always the one of the calendar. */
    private LocalDate festivalDay;

    private LocalDateTime enteredAt;

    /** Null while the person is inside. */
    private LocalDateTime leftAt;

    protected Entry() {
    }

    public Entry(String ticketCode, String holder, LocalDate festivalDay, LocalDateTime enteredAt) {
        this.ticketCode = ticketCode;
        this.holder = holder;
        this.festivalDay = festivalDay;
        this.enteredAt = enteredAt;
    }

    public Long getId() {
        return id;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public String getHolder() {
        return holder;
    }

    public LocalDate getFestivalDay() {
        return festivalDay;
    }

    public LocalDateTime getEnteredAt() {
        return enteredAt;
    }

    public LocalDateTime getLeftAt() {
        return leftAt;
    }

    public void setLeftAt(LocalDateTime leftAt) {
        this.leftAt = leftAt;
    }
}
