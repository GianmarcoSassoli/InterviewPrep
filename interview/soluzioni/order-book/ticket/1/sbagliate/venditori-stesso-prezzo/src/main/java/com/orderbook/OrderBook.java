package com.orderbook;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

/** The orders to buy and sell one stock. An order that cannot trade yet waits in line. */
public class OrderBook {

    public enum Side { BUY, SELL }

    /** An order waiting in line, with the shares it still wants. */
    public record Order(long id, String trader, Side side, int price, int quantity) {

        Order withQuantity(int newQuantity) {
            return new Order(id, trader, side, price, newQuantity);
        }
    }

    public record Trade(String buyer, String seller, int price, int quantity) {}

    private final List<Order> buyers = new ArrayList<>();
    private final List<Order> sellers = new ArrayList<>();
    private final List<Trade> trades = new ArrayList<>();
    private long lastId = 0;

    /** Places an order and returns its id. It trades at once if it can; the rest waits in line. */
    public long place(String trader, Side side, int price, int quantity) {
        requirePositive(price);
        requirePositive(quantity);
        Order order = new Order(++lastId, trader, side, price, quantity);
        int left = trade(order);
        if (left > 0) {
            joinLine(order.withQuantity(left));
        }
        return order.id();
    }

    /** Changes how many shares a waiting order wants. Returns false if the order is not waiting. */
    public boolean changeQuantity(long id, int quantity) {
        requirePositive(quantity);
        for (List<Order> line : List.of(buyers, sellers)) {
            for (int i = 0; i < line.size(); i++) {
                Order order = line.get(i);
                if (order.id() != id) {
                    continue;
                }
                if (quantity <= order.quantity()) {
                    line.set(i, order.withQuantity(quantity));
                } else {
                    line.remove(i);
                    joinLine(order.withQuantity(quantity));
                }
                return true;
            }
        }
        return false;
    }

    /** Takes a waiting order out of the line. Returns false if the order is not waiting. */
    public boolean cancel(long id) {
        return buyers.removeIf(order -> order.id() == id)
                || sellers.removeIf(order -> order.id() == id);
    }

    /** The orders waiting on one side, from the first in line to the last. */
    public List<Order> waiting(Side side) {
        return List.copyOf(lineOf(side));
    }

    /** All the trades so far, oldest first. */
    public List<Trade> trades() {
        return List.copyOf(trades);
    }

    /** The price of the first order in line, if there is one. */
    public OptionalInt bestPrice(Side side) {
        List<Order> line = lineOf(side);
        return line.isEmpty() ? OptionalInt.empty() : OptionalInt.of(line.getFirst().price());
    }

    /** Trades with the orders waiting on the other side. Returns the shares still wanted. */
    private int trade(Order incoming) {
        List<Order> line = lineOf(incoming.side() == Side.BUY ? Side.SELL : Side.BUY);
        int left = incoming.quantity();
        while (left > 0 && !line.isEmpty() && agree(incoming, line.getFirst())) {
            Order first = line.removeFirst();
            int shares = Math.min(left, first.quantity());
            trades.add(tradeBetween(incoming, first, shares));
            left -= shares;
            if (shares < first.quantity()) {
                line.addFirst(first.withQuantity(first.quantity() - shares));
            }
        }
        return left;
    }

    private boolean agree(Order incoming, Order waiting) {
        return incoming.side() == Side.BUY
                ? incoming.price() >= waiting.price()
                : incoming.price() <= waiting.price();
    }

    /** The price is the one of the order that was already waiting. */
    private Trade tradeBetween(Order incoming, Order waiting, int shares) {
        return incoming.side() == Side.BUY
                ? new Trade(incoming.trader(), waiting.trader(), waiting.price(), shares)
                : new Trade(waiting.trader(), incoming.trader(), waiting.price(), shares);
    }

    private void joinLine(Order order) {
        List<Order> line = lineOf(order.side());
        int place = 0;
        while (place < line.size() && !goesBefore(order, line.get(place))) {
            place++;
        }
        line.add(place, order);
    }

    private boolean goesBefore(Order order, Order other) {
        return order.side() == Side.BUY
                ? order.price() > other.price()
                : order.price() <= other.price();
    }

    private List<Order> lineOf(Side side) {
        return side == Side.BUY ? buyers : sellers;
    }

    private static void requirePositive(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException("Price and quantity must be positive");
        }
    }
}
