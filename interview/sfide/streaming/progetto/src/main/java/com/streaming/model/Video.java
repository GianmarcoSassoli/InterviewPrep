package com.streaming.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** An episode of a series. A film is a show with only one video. */
@Entity
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String show;
    private int season;
    private int number;
    private int minutes;

    protected Video() {}

    public Video(String show, int season, int number, int minutes) {
        this.show = show;
        this.season = season;
        this.number = number;
        this.minutes = minutes;
    }

    public Long getId() {
        return id;
    }

    public String getShow() {
        return show;
    }

    public int getSeason() {
        return season;
    }

    public int getNumber() {
        return number;
    }

    public int getMinutes() {
        return minutes;
    }
}
