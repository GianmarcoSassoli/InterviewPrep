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

    /** The transfer to the shop from which this refund has been taken, when there is one. */
    @ManyToOne
    private Payout payout;

    protected Refund() {}

    public Refund(Payment payment, int cents, LocalDateTime createdAt) {
        this.payment = payment;
        this.cents = cents;
        this.createdAt = createdAt;
    }

    public Long getPaymentId() {
        return payment.getId();
    }

    public int getCents() {
        return cents;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setPayout(Payout payout) {
        this.payout = payout;
    }
}
