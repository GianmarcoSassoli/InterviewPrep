package com.jobs.model;

/** The way of a candidate, from the first stage to the last. */
public enum Stage {
    RECEIVED,
    INTERVIEW,
    OFFER,
    HIRED,
    REJECTED;

    /** Whether the company is still deciding. */
    public boolean isInProgress() {
        return this == RECEIVED || this == INTERVIEW || this == OFFER;
    }

    /** The stage after this one, if the company goes on with the candidate. */
    public Stage next() {
        return switch (this) {
            case RECEIVED -> INTERVIEW;
            case INTERVIEW -> OFFER;
            case OFFER -> HIRED;
            default -> throw new IllegalStateException("There is nothing after " + this);
        };
    }
}
