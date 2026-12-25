package com.bank.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    /** The most that can go out in a month. */
    private BigDecimal monthlyLimit;

    protected Account() {
    }

    public Account(String name, BigDecimal monthlyLimit) {
        this.name = name;
        this.monthlyLimit = monthlyLimit;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getMonthlyLimit() {
        return monthlyLimit;
    }
}
