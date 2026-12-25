package com.jobs;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class JobsApiTest extends JobsTest {

    @Autowired MockMvc api;

    @Test
    void theHighestSalaryIsNotLessThanTheLowest() throws Exception {
        String body = """
                {"title": "Cook", "company": "Hotel Aurora", "minSalary": 30000, "maxSalary": 20000}
                """;

        api.perform(post("/api/ads").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anUnknownApplicationIsNotFound() throws Exception {
        api.perform(post("/api/applications/999999/next-stage")).andExpect(status().isNotFound());
    }
}
