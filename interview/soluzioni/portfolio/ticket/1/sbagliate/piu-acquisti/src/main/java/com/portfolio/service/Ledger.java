package com.portfolio.service;

import com.portfolio.model.Side;
import com.portfolio.model.Stock;
import com.portfolio.model.Trade;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Follows the trades of one stock: the shares that are left and those used by each sale. */
public class Ledger {

    /** @param sold where the shares of the sale came from */
    public record Sale(Trade trade, List<Lot> sold) {}

    private final Stock stock;
    private final Deque<Lot> left = new ArrayDeque<>();
    private final List<Sale> sales = new ArrayList<>();

    private Ledger(Stock stock) {
        this.stock = stock;
    }

    /** One ledger for every stock in the trades. */
    public static Collection<Ledger> of(List<Trade> trades) {
        Map<String, Ledger> ledgers = new LinkedHashMap<>();
        for (Trade trade : trades) {
            Stock stock = trade.getStock();
            ledgers.computeIfAbsent(stock.getSymbol(), symbol -> new Ledger(stock)).add(trade);
        }
        return ledgers.values();
    }

    private void add(Trade trade) {
        if (trade.getSide() == Side.BUY) {
            left.addLast(Lot.boughtWith(trade));
        } else {
            sales.add(new Sale(trade, take(trade.getShares())));
        }
    }

    private List<Lot> take(int shares) {
        List<Lot> taken = new ArrayList<>();
        int missing = shares;
        while (missing > 0) {
            Lot lot = left.pollFirst();
            if (lot == null) {
                throw new ConflictException("Too many shares of " + stock.getSymbol() + " sold");
            }
            if (lot.shares() > missing) {
                left.addFirst(lot.with(lot.shares() - missing));
                lot = lot.with(missing);
            }
            taken.add(taken.isEmpty()
                    ? lot
                    : new Lot(lot.shares(), taken.getFirst().unitCost(), lot.day()));
            missing -= lot.shares();
        }
        return taken;
    }

    public Stock stock() {
        return stock;
    }

    public List<Lot> left() {
        return List.copyOf(left);
    }

    public int sharesLeft() {
        return left.stream().mapToInt(Lot::shares).sum();
    }

    public List<Sale> sales() {
        return List.copyOf(sales);
    }
}
