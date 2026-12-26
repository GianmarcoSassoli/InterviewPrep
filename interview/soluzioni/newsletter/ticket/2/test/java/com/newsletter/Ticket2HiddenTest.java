package com.newsletter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest extends NewsletterTest {

    private static final List<String> READERS =
            List.of("ada@example.com", "bea@example.com", "leo@example.com", "mia@example.com");

    private long march;

    @BeforeEach
    void readers() throws Exception {
        for (String email : READERS) {
            reader(email);
        }
        march = issue("March");
    }

    private void expectCopies(int... copies) {
        for (int i = 0; i < copies.length; i++) {
            assertThat(mailer.received(READERS.get(i), "March")).as(READERS.get(i)).isEqualTo(copies[i]);
        }
    }

    @Test
    void aBrokenAddressDoesNotStopTheOthers() throws Exception {
        mailer.breakAddress("bea@example.com");
        send(march);
        expectCopies(1, 0, 1, 1);
    }

    @Test
    void sendingAgainReachesOnlyWhoIsMissing() throws Exception {
        mailer.breakAddress("bea@example.com");
        send(march);
        mailer.repair();
        send(march).andExpect(status().isOk()).andExpect(jsonPath("$.readers").value(4));
        expectCopies(1, 1, 1, 1);
        send(march).andExpect(status().isConflict());
        expectCopies(1, 1, 1, 1);
    }

    @Test
    void afterAPowerCutTheOthersGetIt() throws Exception {
        mailer.powerCutAfter(2);
        try {
            send(march);
        } catch (Exception | Error serverIsOff) {
            // nobody answers
        }
        mailer.repair();
        send(march).andExpect(status().isOk());
        expectCopies(1, 1, 1, 1);
    }
}
