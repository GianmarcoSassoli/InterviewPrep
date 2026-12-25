package com.store.model;

import jakarta.persistence.Embeddable;

/** What a warehouse sends for an order. */
@Embeddable
public class Parcel {

    private String warehouse;
    private String product;
    private int pieces;

    protected Parcel() {
    }

    public Parcel(String warehouse, String product, int pieces) {
        this.warehouse = warehouse;
        this.product = product;
        this.pieces = pieces;
    }

    public String getWarehouse() {
        return warehouse;
    }

    public String getProduct() {
        return product;
    }

    public int getPieces() {
        return pieces;
    }
}
