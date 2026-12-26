package com.warehouse.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

/** Boxes that have come or gone. */
@Entity
public class Movement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Batch batch;

    /** Above zero for boxes that come, below zero for boxes that go. */
    private int boxes;

    private String reason;
    private LocalDateTime happenedAt;

    protected Movement() {}

    public Movement(Batch batch, int boxes, String reason, LocalDateTime happenedAt) {
        this.batch = batch;
        this.boxes = boxes;
        this.reason = reason;
        this.happenedAt = happenedAt;
    }

    public int getBoxes() {
        return boxes;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getHappenedAt() {
        return happenedAt;
    }
}
