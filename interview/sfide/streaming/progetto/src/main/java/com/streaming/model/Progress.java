package com.streaming.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

/** Where an account has stopped in a video, and when. */
@Entity
public class Progress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long accountId;

    @ManyToOne(optional = false)
    private Video video;

    private int minuteReached;
    private LocalDateTime watchedAt;

    protected Progress() {}

    public Progress(long accountId, Video video, int minuteReached, LocalDateTime watchedAt) {
        this.accountId = accountId;
        this.video = video;
        this.minuteReached = minuteReached;
        this.watchedAt = watchedAt;
    }

    public void update(int minuteReached, LocalDateTime watchedAt) {
        this.minuteReached = minuteReached;
        this.watchedAt = watchedAt;
    }

    public Video getVideo() {
        return video;
    }

    public int getMinuteReached() {
        return minuteReached;
    }

    public LocalDateTime getWatchedAt() {
        return watchedAt;
    }
}
