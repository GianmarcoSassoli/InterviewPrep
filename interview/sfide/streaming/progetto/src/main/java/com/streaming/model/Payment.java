package com.streaming.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;

@Entity
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Account account;

    private LocalDate paidOn;
    private int cents;
    private String reason;

    protected Payment() {}

    public Payment(Account account, LocalDate paidOn, int cents, String reason) {
        this.account = account;
        this.paidOn = paidOn;
        this.cents = cents;
        this.reason = reason;
    }

    public LocalDate getPaidOn() {
        return paidOn;
    }

    public int getCents() {
        return cents;
    }

    public String getReason() {
        return reason;
    }
}
