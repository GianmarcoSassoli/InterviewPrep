package com.newsletter.service;

import com.newsletter.model.Delivery;
import com.newsletter.model.Issue;
import com.newsletter.model.Subscriber;
import com.newsletter.model.Subscriber.State;
import com.newsletter.repository.DeliveryRepository;
import com.newsletter.repository.IssueRepository;
import com.newsletter.repository.SubscriberRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Sends an issue to the readers. */
@Service
public class SendingService {

    private final IssueRepository issues;
    private final SubscriberRepository subscribers;
    private final DeliveryRepository deliveries;
    private final Mailer mailer;
    private final Clock clock;

    public SendingService(
            IssueRepository issues,
            SubscriberRepository subscribers,
            DeliveryRepository deliveries,
            Mailer mailer,
            Clock clock) {
        this.issues = issues;
        this.subscribers = subscribers;
        this.deliveries = deliveries;
        this.mailer = mailer;
        this.clock = clock;
    }

    @Transactional
    public void send(long issueId) {
        Issue issue = issues.findById(issueId).orElseThrow();
        if (issue.isSent()) {
            throw new ConflictException("This issue has already been sent");
        }
        List<Subscriber> readers = subscribers.findByStateNot(State.LEFT);
        LocalDateTime now = LocalDateTime.now(clock);
        for (Subscriber reader : readers) {
            mailer.send(reader.getEmail(), issue.getSubject(), textFor(issue, reader));
        }
        for (Subscriber reader : readers) {
            deliveries.save(new Delivery(issue.getId(), reader.getId(), now));
        }
        issue.setSentAt(now);
    }

    private String textFor(Issue issue, Subscriber reader) {
        return issue.getText() + "\n\nTo stop receiving it, open /leave/" + reader.getToken();
    }
}
