package com.newsletter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class Ticket3HiddenTest extends NewsletterTest {

    private void expectCopies(int copies) throws Exception {
        String subject = "Issue " + issues.count();
        send(issue(subject)).andExpect(status().isOk());
        assertThat(mailer.received("ada@example.com", subject)).isEqualTo(copies);
    }

    @Test
    void anOldLinkDoesNotBringBackWhoHasLeft() throws Exception {
        subscribe("ada@example.com");
        String confirm = mailer.linkSentTo("ada@example.com");
        open("confirm", confirm);
        expectCopies(1);
        open("leave", mailer.linkSentTo("ada@example.com")).andExpect(status().isOk());
        open("confirm", confirm);
        expectCopies(0);
    }

    @Test
    void whoHasNotConfirmedGetsNothing() throws Exception {
        subscribe("ada@example.com");
        expectCopies(0);
        open("confirm", mailer.linkSentTo("ada@example.com"));
        expectCopies(1);
    }

    @Test
    void openingTheLinkTwiceIsNotAMistake() throws Exception {
        subscribe("ada@example.com");
        String confirm = mailer.linkSentTo("ada@example.com");
        open("confirm", confirm).andExpect(status().isOk());
        open("confirm", confirm).andExpect(status().isOk());
        expectCopies(1);
    }
}
