package com.expenses;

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
class TripApiTest extends TripTest {

    @Autowired MockMvc api;

    @Test
    void aNewExpenseAppearsInTheTrip() throws Exception {
        postExpense(4000).andExpect(status().isCreated());

        api.perform(get("/api/trips/" + porto))
                .andExpect(jsonPath("$.expenses[0].payer").value("Marco"))
                .andExpect(jsonPath("$.members[1].balance").value(-2000));
    }

    @Test
    void anExpenseOfZeroIsRefused() throws Exception {
        postExpense(0).andExpect(status().isBadRequest());
    }

    @Test
    void anUnknownTripIsNotFound() throws Exception {
        api.perform(get("/api/trips/999999")).andExpect(status().isNotFound());
    }

    private ResultActions postExpense(int amount) throws Exception {
        String body = """
                {"title": "Lunch", "day": "2026-10-02", "amount": %d, "payerId": %d, "sharedBy": [%d, %d]}
                """.formatted(amount, marco, marco, ines);
        return api.perform(post("/api/trips/" + porto + "/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
