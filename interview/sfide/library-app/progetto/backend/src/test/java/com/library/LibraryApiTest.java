package com.library;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.model.Loan;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class LibraryApiTest extends LibraryTest {

    @Autowired MockMvc api;

    @Test
    void anUnknownLoanIsNotFound() throws Exception {
        api.perform(post("/api/loans/999999/return")).andExpect(status().isNotFound());
    }

    @Test
    void theWaitingListShowsWhoIsReady() throws Exception {
        ready(ben, 5);
        waiting(carla, 1);

        api.perform(get("/api/holds"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].memberName").value("Ben"))
                .andExpect(jsonPath("$[0].ready").value(true))
                .andExpect(jsonPath("$[0].pickupBy").value(LocalDate.now().plusDays(3).toString()))
                .andExpect(jsonPath("$[1].memberName").value("Carla"))
                .andExpect(jsonPath("$[1].ready").value(false))
                .andExpect(jsonPath("$[1].position").value(1));
    }

    @Test
    void returningABookUpdatesTheWaitingList() throws Exception {
        Loan loan = lentTo(anna);
        waiting(ben, 5);

        api.perform(post("/api/loans/" + loan.getId() + "/return")).andExpect(status().isOk());

        api.perform(get("/api/holds"))
                .andExpect(jsonPath("$[0].memberName").value("Ben"))
                .andExpect(jsonPath("$[0].ready").value(true));
    }
}
