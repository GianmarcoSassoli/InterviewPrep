package com.bank.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/** A payment that the bank makes every month. */
@Entity
@Table(name = "standing_orders")
public class StandingOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Account account;

    private String recipient;
    private BigDecimal amount;
    private LocalDate firstDay;

    protected StandingOrder() {
    }

    public StandingOrder(Account account, String recipient, BigDecimal amount, LocalDate firstDay) {
        this.account = account;
        this.recipient = recipient;
        this.amount = amount;
        this.firstDay = firstDay;
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public String getRecipient() {
        return recipient;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getFirstDay() {
        return firstDay;
    }
}
