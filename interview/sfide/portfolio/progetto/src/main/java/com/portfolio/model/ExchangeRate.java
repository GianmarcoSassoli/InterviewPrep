package com.portfolio.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.LocalDate;

/** How many euros one unit of a currency was worth. The central bank publishes it on working days. */
@Entity
public class ExchangeRate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String currency;

    @Column(name = "published_on")
    private LocalDate day;

    @Column(precision = 19, scale = 6)
    private BigDecimal euros;

    protected ExchangeRate() {}

    public ExchangeRate(String currency, LocalDate day, BigDecimal euros) {
        this.currency = currency;
        this.day = day;
        this.euros = euros;
    }

    public BigDecimal getEuros() {
        return euros;
    }
}
