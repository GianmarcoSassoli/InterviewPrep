package com.videos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

/** A message for a customer. */
@Entity
public class Notice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long customerId;
    private String text;
    private LocalDateTime sentAt;

    protected Notice() {}

    public Notice(long customerId, String text, LocalDateTime sentAt) {
        this.customerId = customerId;
        this.text = text;
        this.sentAt = sentAt;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}
