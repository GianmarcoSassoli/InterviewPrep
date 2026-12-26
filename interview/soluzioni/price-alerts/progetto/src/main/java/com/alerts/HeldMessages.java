package com.alerts;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The messages waiting for a customer's quiet hours to end. */
public class HeldMessages {

    private final Map<String, List<Message>> held = new LinkedHashMap<>();

    public void hold(Message message) {
        held.computeIfAbsent(message.customer(), customer -> new ArrayList<>()).add(message);
    }

    public Set<String> customers() {
        return Set.copyOf(held.keySet());
    }

    /** Takes out everything that is waiting for a customer. */
    public List<Message> release(String customer) {
        List<Message> messages = held.remove(customer);
        return messages == null ? List.of() : messages;
    }
}
