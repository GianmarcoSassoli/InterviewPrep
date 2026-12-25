package com.music.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/** A song that somebody listened to. */
@Entity
@Table(name = "plays")
public class Play {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Song song;

    private Instant playedAt;

    protected Play() {
    }

    public Play(Song song, Instant playedAt) {
        this.song = song;
        this.playedAt = playedAt;
    }

    public Long getId() {
        return id;
    }

    public Song getSong() {
        return song;
    }

    public Instant getPlayedAt() {
        return playedAt;
    }
}
