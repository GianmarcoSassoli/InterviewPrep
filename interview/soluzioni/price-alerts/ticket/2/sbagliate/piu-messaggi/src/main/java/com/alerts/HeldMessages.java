package com.alerts;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The messages waiting for a customer's quiet hours to end. */
public class HeldMessages {

    private final Map<String, Message> held = new LinkedHashMap<>();

    public void hold(Message message) {
        held.put(message.customer(), message);
    }

    public Set<String> customers() {
        return Set.copyOf(held.keySet());
    }

    /** Takes out everything that is waiting for a customer. */
    public List<Message> release(String customer) {
        Message message = held.remove(customer);
        return message == null ? List.of() : List.of(message);
    }
}
