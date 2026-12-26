package com.portfolio.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** A stock that a customer finds interesting, with a personal note. */
@Entity
public class FollowedStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long portfolioId;

    @ManyToOne(optional = false)
    private Stock stock;

    private String note;

    protected FollowedStock() {}

    public FollowedStock(long portfolioId, Stock stock, String note) {
        this.portfolioId = portfolioId;
        this.stock = stock;
        this.note = note;
    }

    public Stock getStock() {
        return stock;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
