package com.payments.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;

/** Money that a customer pays to a shop. All amounts are in cents. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"shop_id", "request_key"}))
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Shop shop;

    /** Chosen by the shop. It sends the same one when it repeats the same request. */
    @Column(name = "request_key")
    private String requestKey;

    private String card;
    private int cents;
    private int refundedCents;

    @Enumerated(EnumType.STRING)
    private PaymentState state = PaymentState.WAITING;

    private LocalDateTime createdAt;
    private boolean asked;

    /** The transfer to the shop that has this payment inside, when there is one. */
    @ManyToOne
    private Payout payout;

    protected Payment() {}

    public Payment(Shop shop, String requestKey, String card, int cents, LocalDateTime createdAt) {
        this.shop = shop;
        this.requestKey = requestKey;
        this.card = card;
        this.cents = cents;
        this.createdAt = createdAt;
    }

    public boolean isAsked() {
        return asked;
    }

    public void setAsked(boolean asked) {
        this.asked = asked;
    }

    /** The name of this payment for the bank. */
    public String reference() {
        return "P-" + id;
    }

    public Long getId() {
        return id;
    }

    public Shop getShop() {
        return shop;
    }

    public String getCard() {
        return card;
    }

    public int getCents() {
        return cents;
    }

    public int getRefundedCents() {
        return refundedCents;
    }

    public PaymentState getState() {
        return state;
    }

    public void setState(PaymentState state) {
        this.state = state;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setPayout(Payout payout) {
        this.payout = payout;
    }
}
