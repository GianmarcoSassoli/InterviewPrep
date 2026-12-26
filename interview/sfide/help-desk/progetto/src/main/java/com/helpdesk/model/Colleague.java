package com.helpdesk.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** Somebody who answers the customers. */
@Entity
public class Colleague {

    @Id
    private String name;

    private boolean away;

    protected Colleague() {}

    public Colleague(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public boolean isAway() {
        return away;
    }

    public void setAway(boolean away) {
        this.away = away;
    }
}
