package com.helpdesk.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/** Something that a customer needs. */
@Entity
@Table(name = "requests")
public class Request {

    public enum State {
        /** It is our turn. */
        OPEN,
        /** We have asked something, and the customer has to answer. */
        ASKED,
        CLOSED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customer;
    private String subject;
    private boolean urgent;

    @Enumerated(EnumType.STRING)
    private State state;

    @ManyToOne
    private Colleague colleague;

    /** When we should have finished. */
    private LocalDateTime deadline;

    private LocalDateTime askedAt;
    private LocalDateTime closedAt;

    protected Request() {}

    public Request(String customer, String subject, boolean urgent) {
        this.customer = customer;
        this.subject = subject;
        this.urgent = urgent;
    }

    public void open(LocalDateTime newDeadline) {
        state = State.OPEN;
        deadline = newDeadline;
        askedAt = null;
        closedAt = null;
    }

    public void ask(LocalDateTime now) {
        state = State.ASKED;
        askedAt = now;
    }

    public void close(LocalDateTime now) {
        state = State.CLOSED;
        closedAt = now;
    }

    public Long getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public String getSubject() {
        return subject;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public State getState() {
        return state;
    }

    public Colleague getColleague() {
        return colleague;
    }

    public void setColleague(Colleague colleague) {
        this.colleague = colleague;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public LocalDateTime getAskedAt() {
        return askedAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }
}
