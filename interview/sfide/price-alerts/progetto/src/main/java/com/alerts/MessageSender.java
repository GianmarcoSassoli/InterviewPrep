package com.alerts;

import java.time.LocalDateTime;

/** Sends a message now, or holds it until the customer can be disturbed. */
public class MessageSender {

    private final CustomerSettings settings;
    private final HeldMessages held;
    private final Outbox outbox;

    public MessageSender(CustomerSettings settings, HeldMessages held, Outbox outbox) {
        this.settings = settings;
        this.held = held;
        this.outbox = outbox;
    }

    public void send(Message message, LocalDateTime now) {
        if (settings.canBeDisturbed(message.customer(), now)) {
            outbox.send(message);
        } else {
            held.hold(message);
        }
    }

    public void releaseHeld(LocalDateTime now) {
        for (String customer : held.customers()) {
            if (settings.canBeDisturbed(customer, now)) {
                held.release(customer).forEach(outbox::send);
            }
        }
    }
}
