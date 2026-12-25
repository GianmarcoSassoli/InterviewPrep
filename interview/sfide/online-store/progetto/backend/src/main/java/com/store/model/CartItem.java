package com.store.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** A product in the cart of a customer. */
@Entity
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customer;

    @ManyToOne(optional = false)
    private Product product;

    private int quantity;

    protected CartItem() {
    }

    public CartItem(String customer, Product product) {
        this.customer = customer;
        this.product = product;
    }

    public void add(int pieces) {
        quantity += pieces;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }
}
