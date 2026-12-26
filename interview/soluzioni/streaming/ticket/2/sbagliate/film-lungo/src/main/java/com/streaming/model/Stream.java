package com.streaming.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Duration;
import java.time.LocalDateTime;

/** A device that is playing a video. It sends a signal every minute, also when it is paused. */
@Entity
@Table(name = "streams")
public class Stream {

    private static final Duration SILENCE = Duration.ofMinutes(3);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Account account;

    private String device;

    @ManyToOne(optional = false)
    private Video video;

    private LocalDateTime lastSignal;

    protected Stream() {}

    public Stream(Account account, String device, Video video, LocalDateTime now) {
        this.account = account;
        this.device = device;
        this.video = video;
        this.lastSignal = now;
    }

    /** After some minutes without a signal, the device has been turned off. */
    public boolean isActive(LocalDateTime now) {
        return !now.isAfter(lastSignal.plus(SILENCE));
    }

    public void signal(LocalDateTime now) {
        if (lastSignal == null) {
            lastSignal = now;
        }
    }

    public Account getAccount() {
        return account;
    }

    public String getDevice() {
        return device;
    }

    public Video getVideo() {
        return video;
    }
}
