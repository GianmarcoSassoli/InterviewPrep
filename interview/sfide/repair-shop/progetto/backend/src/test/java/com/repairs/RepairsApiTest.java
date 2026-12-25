package com.repairs;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class RepairsApiTest extends RepairsTest {

    @Autowired MockMvc api;

    @Test
    void aNewJobAnswersWithThePrice() throws Exception {
        String body = """
                {"customer": "Mia", "device": "PHONE", "problem": "Old battery", "urgency": "FAST",
                 "partId": %d, "quantity": 1}
                """.formatted(battery.getId());

        api.perform(post("/api/jobs").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.price").value(6000));
    }

    @Test
    void anUnknownJobIsNotFound() throws Exception {
        api.perform(post("/api/jobs/999999/start")).andExpect(status().isNotFound());
    }
}
