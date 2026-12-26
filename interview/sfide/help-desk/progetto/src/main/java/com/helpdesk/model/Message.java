package com.helpdesk.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

/** What the customer and our colleagues write to each other about a request. */
@Entity
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long requestId;
    private String author;
    private String text;
    private LocalDateTime writtenAt;

    protected Message() {}

    public Message(long requestId, String author, String text, LocalDateTime writtenAt) {
        this.requestId = requestId;
        this.author = author;
        this.text = text;
        this.writtenAt = writtenAt;
    }

    public String getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getWrittenAt() {
        return writtenAt;
    }
}
