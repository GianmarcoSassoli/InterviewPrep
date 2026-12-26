package com.newsletter.web;

import com.newsletter.model.Subscriber.State;
import com.newsletter.repository.SubscriberRepository;
import com.newsletter.service.SubscriptionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/subscribers")
class SubscriberController {

    record Numbers(long active, long waiting) {}

    private final SubscriptionService subscriptions;
    private final SubscriberRepository subscribers;

    SubscriberController(SubscriptionService subscriptions, SubscriberRepository subscribers) {
        this.subscriptions = subscriptions;
        this.subscribers = subscribers;
    }

    @GetMapping("/numbers")
    Numbers numbers() {
        return new Numbers(
                subscribers.countByState(State.ACTIVE), subscribers.countByState(State.WAITING));
    }

    @PostMapping
    void subscribe(@RequestParam String email) {
        subscriptions.subscribe(email);
    }

    @PostMapping("/confirm/{token}")
    void confirm(@PathVariable String token) {
        subscriptions.confirm(token);
    }

    @PostMapping("/leave/{token}")
    void leave(@PathVariable String token) {
        subscriptions.leave(token);
    }
}
