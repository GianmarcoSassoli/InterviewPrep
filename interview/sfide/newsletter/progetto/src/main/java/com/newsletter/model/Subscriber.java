package com.newsletter.model;

import com.newsletter.model.Subscriber.State;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Somebody who has written an address in the form of the website. */
@Entity
public class Subscriber {

    public enum State {
        /** Has not opened the link in the first message. */
        WAITING,
        ACTIVE,
        LEFT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;

    @Enumerated(EnumType.STRING)
    private State state = State.WAITING;

    /** The secret part of the links in the messages. */
    private String token;

    protected Subscriber() {}

    public Subscriber(String email, String token) {
        this.email = email;
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public String getToken() {
        return token;
    }
}
