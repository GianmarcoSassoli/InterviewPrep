package com.alerts;

/**
 * A customer wants to know when a stock reaches a price. All prices are in cents.
 *
 * @param ready false after the customer has been told
 */
public record Alert(
        long id, String customer, String stock, Direction direction, long target, boolean ready) {

    public enum Direction { ABOVE, BELOW }

    public boolean isReachedBy(long price) {
        return switch (direction) {
            case ABOVE -> price >= target;
            case BELOW -> price <= target;
        };
    }

    public Alert withReady(boolean newReady) {
        return new Alert(id, customer, stock, direction, target, newReady);
    }

    public Alert withTarget(long newTarget) {
        return new Alert(id, customer, stock, direction, newTarget, ready);
    }
}
