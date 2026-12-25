package com.entry;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class EntryApiTest extends EntryTest {

    @Autowired MockMvc api;

    @Test
    void theDayShowsWhoCameIn() throws Exception {
        ticket("JZ-A1", "Ada");
        enter("JZ-A1");

        api.perform(get("/api/days/" + FRIDAY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tickets[0].code").value("JZ-A1"))
                .andExpect(jsonPath("$.entries[0].holder").value("Ada"))
                .andExpect(jsonPath("$.rush.people").value(1));
    }

    @Test
    void anUnknownTicketIsNotFound() throws Exception {
        String body = "{\"code\": \"JZ-Z9\"}";

        api.perform(post("/api/entries").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }
}
