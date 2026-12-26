package com.payments.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

/** Money that we transfer to a shop. */
@Entity
public class Payout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Shop shop;

    private int cents;
    private LocalDateTime sentAt;

    protected Payout() {}

    public Payout(Shop shop, int cents, LocalDateTime sentAt) {
        this.shop = shop;
        this.cents = cents;
        this.sentAt = sentAt;
    }

    public int getCents() {
        return cents;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}
