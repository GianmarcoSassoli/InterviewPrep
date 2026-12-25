package com.league;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class LeagueApiTest extends LeagueTest {

    @Autowired MockMvc api;

    @Test
    void theMatchesAreInOrderOfDay() throws Exception {
        plan(lions, tigers, SUNDAY.plusWeeks(1));
        plan(panthers, lions, SUNDAY);

        api.perform(get("/api/matches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].home").value("Panthers"))
                .andExpect(jsonPath("$[1].home").value("Lions"));
    }

    @Test
    void anUnknownTeamIsNotFound() throws Exception {
        api.perform(get("/api/teams/999999")).andExpect(status().isNotFound());
    }
}
