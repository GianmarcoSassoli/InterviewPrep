package com.portfolio.service;

import com.portfolio.model.Trade;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Shares bought together.
 *
 * @param unitCost what each share has cost, with its part of the fee, in the currency of the stock
 */
public record Lot(int shares, BigDecimal unitCost, LocalDate day) {

    static Lot boughtWith(Trade trade) {
        BigDecimal feePerShare =
                trade.getFee().divide(BigDecimal.valueOf(trade.getShares()), 10, RoundingMode.HALF_UP);
        return new Lot(trade.getShares(), trade.getPrice().add(feePerShare), trade.getDay());
    }

    Lot with(int otherShares) {
        return new Lot(otherShares, unitCost, day);
    }

    public BigDecimal cost() {
        return unitCost.multiply(BigDecimal.valueOf(shares));
    }
}
