package com.photos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Who wants to see the photos of whom. */
@Entity
public class Follow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long who;
    private long whom;

    protected Follow() {}

    public Follow(long who, long whom) {
        this.who = who;
        this.whom = whom;
    }
}
