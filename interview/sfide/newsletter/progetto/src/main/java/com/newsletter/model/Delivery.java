package com.newsletter.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

/** An issue that has left for a reader. */
@Entity
public class Delivery {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long issueId;
    private long subscriberId;
    private LocalDateTime sentAt;

    protected Delivery() {}

    public Delivery(long issueId, long subscriberId, LocalDateTime sentAt) {
        this.issueId = issueId;
        this.subscriberId = subscriberId;
        this.sentAt = sentAt;
    }

    public long getSubscriberId() {
        return subscriberId;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}
