package com.alerts;

/** A company replaces its shares: every {@code oldShares} become {@code newShares}. */
public record StockSplit(String stock, int oldShares, int newShares) {

    public StockSplit {
        if (oldShares <= 0 || newShares <= 0) {
            throw new IllegalArgumentException("The number of shares must be positive");
        }
    }

    /** What an old price, in cents, is worth after the split. */
    public long adjust(long price) {
        return Math.round((double) price * oldShares / newShares);
    }
}
