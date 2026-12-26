package com.payments.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

/** Money that a shop gives back to a customer. */
@Entity
public class Refund {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Payment payment;

    private int cents;
    private LocalDateTime createdAt;

    protected Refund() {}

    public Refund(Payment payment, int cents, LocalDateTime createdAt) {
        this.payment = payment;
        this.cents = cents;
        this.createdAt = createdAt;
    }

    public int getCents() {
        return cents;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
