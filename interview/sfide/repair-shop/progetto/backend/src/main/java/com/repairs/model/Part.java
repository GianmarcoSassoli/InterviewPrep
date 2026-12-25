package com.repairs.model;

import com.repairs.error.ConflictException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A spare part on the shelf. */
@Entity
@Table(name = "parts")
public class Part {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private int stock;

    /** In cents. */
    private int price;

    protected Part() {
    }

    public Part(String name, int stock, int price) {
        this.name = name;
        this.stock = stock;
        this.price = price;
    }

    public void take(int quantity) {
        if (quantity > stock) {
            throw new ConflictException("Only " + stock + " left: " + name);
        }
        stock -= quantity;
    }

    public void putBack(int quantity) {
        stock += quantity;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getStock() {
        return stock;
    }

    public int getPrice() {
        return price;
    }
}
