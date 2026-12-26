package com.payments.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

/** Something that our office wants to remember about a shop. */
@Entity
public class ShopNote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long shopId;
    private String text;
    private LocalDateTime writtenAt;

    protected ShopNote() {}

    public ShopNote(long shopId, String text, LocalDateTime writtenAt) {
        this.shopId = shopId;
        this.text = text;
        this.writtenAt = writtenAt;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getWrittenAt() {
        return writtenAt;
    }
}
