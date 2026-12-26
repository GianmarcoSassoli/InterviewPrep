package com.newsletter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class SubscriptionTest extends NewsletterTest {

    private void expectNumbers(int active, int waiting) throws Exception {
        api.perform(get("/api/subscribers/numbers"))
                .andExpect(jsonPath("$.active").value(active))
                .andExpect(jsonPath("$.waiting").value(waiting));
    }

    @Test
    void anAddressMustBeConfirmed() throws Exception {
        subscribe("ada@example.com").andExpect(status().isOk());
        expectNumbers(0, 1);
        assertThat(mailer.received("ada@example.com", "Please confirm")).isEqualTo(1);

        open("confirm", mailer.linkSentTo("ada@example.com")).andExpect(status().isOk());
        expectNumbers(1, 0);
    }

    @Test
    void aReaderIsNotCountedTwice() throws Exception {
        reader("ada@example.com");
        subscribe("ada@example.com").andExpect(status().isOk());
        expectNumbers(1, 0);
    }

    @Test
    void aReaderCanLeave() throws Exception {
        reader("ada@example.com");
        open("leave", mailer.linkSentTo("ada@example.com")).andExpect(status().isOk());
        expectNumbers(0, 0);
    }

    @Test
    void wrongAddressesAndLinksAreRefused() throws Exception {
        subscribe("nobody").andExpect(status().isBadRequest());
        open("confirm", "wrong").andExpect(status().isNotFound());
    }
}
