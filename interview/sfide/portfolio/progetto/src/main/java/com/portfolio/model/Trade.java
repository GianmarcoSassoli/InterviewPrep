package com.portfolio.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Shares bought or sold. Price and fee are in the currency of the stock. */
@Entity
public class Trade {

    /** What the bank says about a trade. */
    public record Details(
            LocalDate day, Side side, Stock stock, int shares, BigDecimal price, BigDecimal fee) {}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Portfolio portfolio;

    private String bank;

    /** The number that the bank gives to the trade. */
    private String number;

    @Column(name = "traded_on")
    private LocalDate day;

    @Enumerated(EnumType.STRING)
    private Side side;

    @ManyToOne(optional = false)
    private Stock stock;

    private int shares;

    @Column(precision = 19, scale = 6)
    private BigDecimal price;

    @Column(precision = 19, scale = 6)
    private BigDecimal fee;

    protected Trade() {}

    public Trade(Portfolio portfolio, String bank, String number, Details details) {
        this.portfolio = portfolio;
        this.bank = bank;
        this.number = number;
        set(details);
    }

    public void set(Details details) {
        day = details.day();
        side = details.side();
        stock = details.stock();
        shares = details.shares();
        price = details.price();
        fee = details.fee();
    }

    public Long getId() {
        return id;
    }

    public String getBank() {
        return bank;
    }

    public String getNumber() {
        return number;
    }

    public LocalDate getDay() {
        return day;
    }

    public Side getSide() {
        return side;
    }

    public Stock getStock() {
        return stock;
    }

    public int getShares() {
        return shares;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BigDecimal getFee() {
        return fee;
    }
}
