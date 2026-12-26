package com.photos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Who does not want to have anything to do with whom. */
@Entity
@Table(name = "blocks")
public class Block {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long who;
    private long whom;

    protected Block() {}

    public Block(long who, long whom) {
        this.who = who;
        this.whom = whom;
    }

    public long getWho() {
        return who;
    }

    public long getWhom() {
        return whom;
    }
}
