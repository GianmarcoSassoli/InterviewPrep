package com.store.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.ManyToOne;

@Embeddable
public class PurchaseLine {

    @ManyToOne(optional = false)
    private Product product;

    private int quantity;

    /** What a piece cost on the day of the order, in cents. */
    private int unitPrice;

    protected PurchaseLine() {
    }

    PurchaseLine(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getPrice();
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getUnitPrice() {
        return unitPrice;
    }
}
