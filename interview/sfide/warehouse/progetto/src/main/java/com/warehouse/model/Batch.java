package com.warehouse.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Boxes of a product that have arrived together and stay in one place. */
@Entity
public class Batch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Product product;

    private String place;

    /** How many boxes are still free. */
    private int quantity;

    /** The last day when the food is good. Null if nothing is written on the boxes. */
    private LocalDate expires;

    private LocalDateTime arrivedAt;

    /** When somebody has counted these boxes the last time. */
    private LocalDateTime countedAt;

    protected Batch() {}

    public Batch(Product product, String place, LocalDate expires, LocalDateTime arrivedAt) {
        this.product = product;
        this.place = place;
        this.expires = expires;
        this.arrivedAt = arrivedAt;
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public String getPlace() {
        return place;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getExpires() {
        return expires;
    }

    public LocalDateTime getArrivedAt() {
        return arrivedAt;
    }

    public LocalDateTime getCountedAt() {
        return countedAt;
    }

    public void setCountedAt(LocalDateTime countedAt) {
        this.countedAt = countedAt;
    }
}
