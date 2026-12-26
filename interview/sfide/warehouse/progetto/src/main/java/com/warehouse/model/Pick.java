package com.warehouse.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Boxes of one batch that have been put aside for an order. */
@Entity
public class Pick {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private OrderLine line;

    @ManyToOne(optional = false)
    private Batch batch;

    private int quantity;

    protected Pick() {}

    public Pick(OrderLine line, Batch batch, int quantity) {
        this.line = line;
        this.batch = batch;
        this.quantity = quantity;
    }

    public Batch getBatch() {
        return batch;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
