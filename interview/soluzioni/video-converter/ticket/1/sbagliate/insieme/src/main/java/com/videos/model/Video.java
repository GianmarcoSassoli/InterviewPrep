package com.videos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

/** A video that a customer has uploaded. */
@Entity
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Customer customer;

    private String title;

    /** Where the storage keeps what was uploaded. */
    private String fileHash;

    @Enumerated(EnumType.STRING)
    private VideoState state;

    private LocalDateTime waitingSince;

    /** The machine that has it, or that had it last if it is ready. */
    private String machine;

    private int attempts;
    private LocalDateTime startedAt;
    private LocalDateTime lastSign;

    protected Video() {}

    public Video(Customer customer, String title, String fileHash, LocalDateTime uploadedAt) {
        this.customer = customer;
        this.title = title;
        this.fileHash = fileHash;
        this.waitingSince = uploadedAt;
        this.state = VideoState.WAITING;
    }

    public void giveTo(String newMachine, LocalDateTime now) {
        state = VideoState.CONVERTING;
        machine = newMachine;
        attempts++;
        startedAt = now;
        lastSign = now;
    }

    /** The machine says that it is still working. */
    public void sign(LocalDateTime now) {
        lastSign = now;
    }

    /** Another machine will try. */
    public void backInLine() {
        state = VideoState.WAITING;
        machine = null;
    }

    public void ready() {
        state = VideoState.READY;
    }

    public void failed() {
        state = VideoState.FAILED;
        machine = null;
    }

    public boolean isWith(String otherMachine) {
        return otherMachine.equals(machine);
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public String getTitle() {
        return title;
    }

    public String getFileHash() {
        return fileHash;
    }

    public VideoState getState() {
        return state;
    }

    public int getAttempts() {
        return attempts;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }
}
