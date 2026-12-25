package com.clinic;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@AutoConfigureMockMvc
class ClinicApiTest extends ClinicTest {

    @Autowired MockMvc api;

    @Test
    void bookingAnswersWithTheVisit() throws Exception {
        postVisit("Karl Vogt", "555 0193")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.patient").value("Karl Vogt"))
                .andExpect(jsonPath("$.to").value("10:30:00"));
    }

    @Test
    void aVisitWithoutAPhoneNumberIsRefused() throws Exception {
        postVisit("Karl Vogt", " ").andExpect(status().isBadRequest());
    }

    @Test
    void anUnknownDoctorIsNotFound() throws Exception {
        api.perform(get("/api/doctors/999999/days/" + TOMORROW)).andExpect(status().isNotFound());
    }

    private ResultActions postVisit(String patient, String phone) throws Exception {
        String body = """
                {"doctorId": %d, "day": "%s", "time": "10:00", "minutes": 30, "urgent": false,
                 "patient": "%s", "phone": "%s"}
                """.formatted(riva.getId(), TOMORROW, patient, phone);
        return api.perform(post("/api/visits").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}
