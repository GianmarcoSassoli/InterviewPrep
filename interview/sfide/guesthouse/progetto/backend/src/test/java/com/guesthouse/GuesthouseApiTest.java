package com.guesthouse;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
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
class GuesthouseApiTest extends GuesthouseTest {

    @Autowired MockMvc api;

    @Test
    void bookingAnswersWithThePrice() throws Exception {
        String body = """
                {"roomId": %d, "guest": "Moreau", "people": 2,
                 "arrival": "2027-03-01", "departure": "2027-03-03"}
                """.formatted(garden.getId());

        api.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.room").value("Garden"))
                .andExpect(jsonPath("$.price").value(14000));
    }

    @Test
    void theDepartureMustBeAfterTheArrival() throws Exception {
        api.perform(get("/api/rooms/offers?arrival=2027-03-03&departure=2027-03-03&people=2"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anUnknownBookingIsNotFound() throws Exception {
        api.perform(delete("/api/bookings/999999")).andExpect(status().isNotFound());
    }
}
