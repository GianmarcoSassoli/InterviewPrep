package com.videos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** The words of a video in a language. */
@Entity
public class Subtitles {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long videoId;
    private String language;

    @Column(length = 20_000)
    private String text;

    protected Subtitles() {}

    public Subtitles(long videoId, String language) {
        this.videoId = videoId;
        this.language = language;
    }

    public String getLanguage() {
        return language;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
