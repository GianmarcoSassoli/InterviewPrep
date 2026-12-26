package com.alerts;

import java.util.ArrayList;
import java.util.List;

/** The messages that have left, oldest first. */
public class Outbox {

    private final List<Message> sent = new ArrayList<>();

    public void send(Message message) {
        sent.add(message);
    }

    public List<String> sentTo(String customer) {
        return sent.stream()
                .filter(message -> message.customer().equals(customer))
                .map(Message::text)
                .toList();
    }
}
