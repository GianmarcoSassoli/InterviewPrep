package com.newsletter.service;

import com.newsletter.model.Subscriber;
import com.newsletter.model.Subscriber.State;
import com.newsletter.repository.SubscriberRepository;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** People who arrive and people who go. */
@Service
@Transactional
public class SubscriptionService {

    private final SubscriberRepository subscribers;
    private final Mailer mailer;

    public SubscriptionService(SubscriberRepository subscribers, Mailer mailer) {
        this.subscribers = subscribers;
        this.mailer = mailer;
    }

    /** Sends a message with a link, to be sure that the address is right. */
    public void subscribe(String address) {
        if (!address.contains("@")) {
            throw new IllegalArgumentException("This is not an email address");
        }
        if (subscribers.existsByEmailAndState(address, State.ACTIVE)) {
            return;
        }
        Subscriber subscriber = new Subscriber(address, UUID.randomUUID().toString());
        subscribers.save(subscriber);
        mailer.send(address, "Please confirm", "Open /confirm/" + subscriber.getToken());
    }

    /** The link in the first message. */
    public void confirm(String token) {
        subscribers.findByToken(token).orElseThrow().setState(State.ACTIVE);
    }

    /** The link at the end of every issue. */
    public void leave(String token) {
        subscribers.findByToken(token).orElseThrow().setState(State.LEFT);
    }
}
