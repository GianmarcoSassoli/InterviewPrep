package com.parking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.parking.model.Stay;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class ParkingApiTest extends ParkingTest {

    @Autowired MockMvc api;

    @Test
    void enteringAnswersWithTheSpot() throws Exception {
        api.perform(post("/api/stays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"plate\": \"DK 44172\", \"kind\": \"MOTORBIKE\", \"resident\": false}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.plate").value("DK44172"))
                .andExpect(jsonPath("$.spot").value("M1"));
    }

    @Test
    void theExitAnswersWithThePrice() throws Exception {
        Stay stay = parked("FW640CZ", "V1", 185);

        api.perform(post("/api/stays/" + stay.getId() + "/exit"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(8.0));
        api.perform(get("/api/stays")).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void anUnknownStayIsNotFound() throws Exception {
        api.perform(post("/api/stays/999999/exit")).andExpect(status().isNotFound());
    }
}
