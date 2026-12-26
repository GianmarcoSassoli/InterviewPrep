package com.newsletter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class Ticket1HiddenTest extends NewsletterTest {

    private void expectCopies(String email, int copies) throws Exception {
        String subject = "Issue " + issues.count();
        send(issue(subject)).andExpect(status().isOk());
        assertThat(mailer.received(email, subject)).isEqualTo(copies);
    }

    @Test
    void capitalLettersAndSpacesMakeNoDifference() throws Exception {
        reader("ada@example.com");
        for (String same : new String[] {"Ada@Example.com", " ada@example.com ", "ADA@EXAMPLE.COM"}) {
            subscribe(same).andExpect(status().isOk());
            open("confirm", mailer.linkSentTo("ada@example.com"));
        }
        expectCopies("ada@example.com", 1);
    }

    @Test
    void whoPressesTwiceIsStillOnePerson() throws Exception {
        subscribe("ada@example.com");
        String first = mailer.linkSentTo("ada@example.com");
        subscribe("ada@example.com").andExpect(status().isOk());
        String second = mailer.linkSentTo("ada@example.com");
        assertThat(mailer.received("ada@example.com", "Please confirm")).isEqualTo(2);
        open("confirm", second).andExpect(status().isOk());
        open("confirm", first);
        expectCopies("ada@example.com", 1);
    }

    @Test
    void whoComesBackGetsOneCopy() throws Exception {
        reader("ada@example.com");
        open("leave", mailer.linkSentTo("ada@example.com"));
        expectCopies("ada@example.com", 0);
        reader("ada@example.com");
        expectCopies("ada@example.com", 1);
        open("leave", mailer.linkSentTo("ada@example.com"));
        expectCopies("ada@example.com", 0);
    }

    @Test
    void whoIsAlreadyAReaderGetsNoMessage() throws Exception {
        reader("ada@example.com");
        subscribe("Ada@example.com");
        assertThat(mailer.received("ada@example.com", "Please confirm")).isEqualTo(1);
    }
}
