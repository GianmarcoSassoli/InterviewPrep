package com.store.model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** An order. */
@Entity
@Table(name = "purchases")
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customer;
    private Instant createdAt;

    /** What the customer has paid, in cents. */
    private int total;

    @ElementCollection
    @OrderColumn
    private List<PurchaseLine> lines = new ArrayList<>();

    @ElementCollection
    @OrderColumn
    private List<Parcel> parcels = new ArrayList<>();

    protected Purchase() {
    }

    public Purchase(String customer, Instant createdAt, int total) {
        this.customer = customer;
        this.createdAt = createdAt;
        this.total = total;
    }

    public void addLine(Product product, int quantity) {
        lines.add(new PurchaseLine(product, quantity));
    }

    public void addParcels(List<Parcel> more) {
        parcels.addAll(more);
    }

    public Long getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public int getTotal() {
        return total;
    }

    public List<PurchaseLine> getLines() {
        return lines;
    }

    public List<Parcel> getParcels() {
        return parcels;
    }
}
