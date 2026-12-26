package com.matchmaking.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

/** A short text that all players read when they open the game. */
@Entity
public class News {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String text;
    private Instant publishedAt;

    protected News() {}

    public News(String text, Instant publishedAt) {
        this.text = text;
        this.publishedAt = publishedAt;
    }

    public Long getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }
}
