package com.newsletter;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class IssueTest extends NewsletterTest {

    @Test
    void anIssueArrivesToAllTheReaders() throws Exception {
        reader("ada@example.com");
        reader("leo@example.com");
        send(issue("March"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.readers").value(2))
                .andExpect(jsonPath("$.sentAt").value("2026-03-10T10:00:00"));

        assertThat(mailer.received("ada@example.com", "March")).isEqualTo(1);
        assertThat(mailer.received("leo@example.com", "March")).isEqualTo(1);
    }

    @Test
    void anIssueIsSentOnce() throws Exception {
        reader("ada@example.com");
        long march = issue("March");
        send(march);
        send(march).andExpect(status().isConflict());

        assertThat(mailer.received("ada@example.com", "March")).isEqualTo(1);
    }

    @Test
    void anIssueCanChangeUntilItIsSent() throws Exception {
        long march = issue("March");
        String text = "{\"subject\": \"Spring\", \"text\": \"More news\"}";
        api.perform(put("/api/issues/" + march).contentType(MediaType.APPLICATION_JSON).content(text))
                .andExpect(jsonPath("$.subject").value("Spring"));

        send(march);
        api.perform(put("/api/issues/" + march).contentType(MediaType.APPLICATION_JSON).content(text))
                .andExpect(status().isConflict());
    }
}
