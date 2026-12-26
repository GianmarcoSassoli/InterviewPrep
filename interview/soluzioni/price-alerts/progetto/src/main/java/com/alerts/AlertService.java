package com.alerts;

import java.time.LocalDateTime;
import java.util.List;

public class AlertService {

    private final AlertBook alerts;
    private final MessageSender sender;

    public AlertService(AlertBook alerts, MessageSender sender) {
        this.alerts = alerts;
        this.sender = sender;
    }

    public Alert create(String customer, String stock, Alert.Direction direction, long target) {
        if (target <= 0) {
            throw new IllegalArgumentException("The price must be positive");
        }
        return alerts.add(customer, stock, direction, target);
    }

    public boolean cancel(long id) {
        return alerts.remove(id);
    }

    public List<Alert> alertsOf(String customer) {
        return alerts.forCustomer(customer);
    }

    /** A new price has come in. */
    public void onPrice(PriceUpdate update) {
        for (Alert alert : alerts.forStock(update.stock())) {
            boolean reached = alert.isReachedBy(update.price());
            if (reached && alert.ready()) {
                sender.send(messageFor(alert, update.price()), update.time());
                alerts.save(alert.withReady(false));
            } else if (!reached && !alert.ready()) {
                alerts.save(alert.withReady(true));
            }
        }
    }

    /** Runs every minute, whether or not prices come in. */
    public void onMinute(LocalDateTime now) {
        sender.releaseHeld(now);
    }

    private Message messageFor(Alert alert, long price) {
        return new Message(alert.customer(), "%s is at %s".formatted(alert.stock(), euros(price)));
    }

    private static String euros(long cents) {
        return "%d.%02d".formatted(cents / 100, cents % 100);
    }
}
