package com.bank.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Money that came in, or went out if the amount is less than zero. */
@Entity
@Table(name = "movements")
public class Movement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Account account;

    @Column(name = "movement_day")
    private LocalDate day;

    /** Who paid or who was paid. */
    private String description;

    private BigDecimal amount;

    protected Movement() {
    }

    public Movement(Account account, LocalDate day, String description, BigDecimal amount) {
        this.account = account;
        this.day = day;
        this.description = description;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public LocalDate getDay() {
        return day;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public boolean isPayment() {
        return amount.signum() < 0;
    }
}
