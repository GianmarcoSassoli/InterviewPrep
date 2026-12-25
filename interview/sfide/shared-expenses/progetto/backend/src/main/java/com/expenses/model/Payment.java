package com.expenses.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Money that a person has given back to another. */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    private Trip trip;

    private Integer fromId;
    private Integer toId;

    /** In cents. */
    private int amount;

    protected Payment() {
    }

    public Payment(Trip trip, Integer fromId, Integer toId, int amount) {
        this.trip = trip;
        this.fromId = fromId;
        this.toId = toId;
        this.amount = amount;
    }

    public Integer getFromId() {
        return fromId;
    }

    public Integer getToId() {
        return toId;
    }

    public int getAmount() {
        return amount;
    }
}
