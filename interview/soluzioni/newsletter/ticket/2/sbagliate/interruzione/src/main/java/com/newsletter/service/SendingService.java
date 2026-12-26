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

    /**
     * Sends the issue to who has not received it yet. If somebody cannot be reached, the issue is
     * not finished and can be sent again.
     */
    @Transactional
    public void send(long issueId) {
        Issue issue = issues.findById(issueId).orElseThrow();
        if (issue.isSent()) {
            throw new ConflictException("This issue has already been sent");
        }
        List<Subscriber> readers = subscribers.findByState(State.ACTIVE);
        boolean finished = true;
        for (Subscriber reader : readers) {
            finished &= isDelivered(issue, reader) || deliver(issue, reader);
        }
        if (finished) {
            issue.setSentAt(LocalDateTime.now(clock));
            issues.save(issue);
        }
    }

    private boolean isDelivered(Issue issue, Subscriber reader) {
        return deliveries.existsByIssueIdAndSubscriberId(issue.getId(), reader.getId());
    }

    /** Returns false if the message could not be sent. */
    private boolean deliver(Issue issue, Subscriber reader) {
        try {
            mailer.send(reader.getEmail(), issue.getSubject(), textFor(issue, reader));
        } catch (MailException e) {
            return false;
        }
        deliveries.save(new Delivery(issue.getId(), reader.getId(), LocalDateTime.now(clock)));
        return true;
    }

    private String textFor(Issue issue, Subscriber reader) {
        return issue.getText() + "\n\nTo stop receiving it, open /leave/" + reader.getToken();
    }
}
