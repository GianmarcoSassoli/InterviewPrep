package com.newsletter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.newsletter.model.Issue;
import com.newsletter.repository.DeliveryRepository;
import com.newsletter.repository.IssueRepository;
import com.newsletter.repository.SubscriberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Starts the application without subscribers. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestClock.class, TestMailer.class})
abstract class NewsletterTest {

    @Autowired MockMvc api;
    @Autowired TestClock clock;
    @Autowired TestMailer mailer;
    @Autowired SubscriberRepository subscribers;
    @Autowired IssueRepository issues;
    @Autowired DeliveryRepository deliveries;

    @BeforeEach
    void startEmpty() {
        deliveries.deleteAll();
        issues.deleteAll();
        subscribers.deleteAll();
        clock.reset();
        mailer.reset();
    }

    ResultActions subscribe(String email) throws Exception {
        return api.perform(post("/api/subscribers").param("email", email));
    }

    /** Opens a link that has arrived by email. */
    ResultActions open(String what, String token) throws Exception {
        return api.perform(post("/api/subscribers/" + what + "/" + token));
    }

    /** Somebody who has subscribed and confirmed. */
    void reader(String email) throws Exception {
        subscribe(email).andExpect(status().isOk());
        open("confirm", mailer.linkSentTo(email)).andExpect(status().isOk());
    }

    long issue(String subject) {
        return issues.save(new Issue(subject, "Some news")).getId();
    }

    ResultActions send(long issue) throws Exception {
        return api.perform(post("/api/issues/" + issue + "/send"));
    }
}
