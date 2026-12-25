package com.trains;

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
class TrainsApiTest extends TrainsTest {

    @Autowired MockMvc api;

    @Test
    void aTripHasItsTrains() throws Exception {
        api.perform(get("/api/trip?from=Eastham&to=Southgate&at=2027-03-15T19:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.legs[0].train").value("Night Star"))
                .andExpect(jsonPath("$.legs[0].departure").value("2027-03-15T20:00:00"));
    }

    @Test
    void aTripNeedsTwoStations() throws Exception {
        api.perform(get("/api/trip?from=Eastham&to=Eastham&at=2027-03-15T19:00"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anUnknownTrainIsNotFound() throws Exception {
        String body = """
                {"trainId": 999999, "day": "2027-03-15", "station": "Eastham", "minutes": 10}
                """;

        api.perform(post("/api/delays").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }
}
