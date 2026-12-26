package com.portfolio.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/** A company on the market. Its prices are in its own currency, for example USD. */
@Entity
public class Stock {

    @Id
    private String symbol;

    private String name;
    private String currency;

    protected Stock() {}

    public Stock(String symbol, String name, String currency) {
        this.symbol = symbol;
        this.name = name;
        this.currency = currency;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public String getCurrency() {
        return currency;
    }
}
