package com.matchmaking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.matchmaking.model.Player;
import org.junit.jupiter.api.Test;

class LobbyTest extends MatchmakingTest {

    @Test
    void theLobbyShowsWhoIsWaiting() throws Exception {
        join(player("Ada", 1000)).andExpect(status().isOk());
        waitMinutes(1);
        join(player("Bea", 1000));

        api.perform(get("/api/lobby"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Ada"))
                .andExpect(jsonPath("$[0].since").value("2026-03-10T18:00:00Z"));
    }

    @Test
    void joiningAgainKeepsTheSamePlace() throws Exception {
        Player ada = player("Ada", 1000);
        join(ada);
        waitMinutes(2);
        join(ada).andExpect(jsonPath("$.since").value("2026-03-10T18:00:00Z"));

        api.perform(get("/api/lobby")).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void aPlayerCanStopWaiting() throws Exception {
        Player ada = player("Ada", 1000);
        join(ada);
        api.perform(delete("/api/lobby/" + ada.getId())).andExpect(status().isNoContent());

        api.perform(get("/api/lobby")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void onlyPlayersCanJoin() throws Exception {
        api.perform(put("/api/lobby/999999")).andExpect(status().isNotFound());
    }
}
