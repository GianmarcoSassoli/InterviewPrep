package com.auction.model;

public enum LotStatus {
    OPEN,
    /** The time is over, but nobody has closed the auction yet. */
    ENDED,
    SOLD,
    UNSOLD
}
