package com.matchmaking;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.matchmaking.model.Match;
import com.matchmaking.model.Player;
import org.junit.jupiter.api.Test;

class RankingTest extends MatchmakingTest {

    @Test
    void theStrongestComeFirst() throws Exception {
        player("Ada", 900);
        player("Bea", 1300);
        player("Cleo", 1100);

        api.perform(get("/api/ranking"))
                .andExpect(jsonPath("$[*].name", contains("Bea", "Cleo", "Ada")))
                .andExpect(jsonPath("$[*].position", contains(1, 2, 3)));
    }

    @Test
    void theRankingHasPages() throws Exception {
        player("Ada", 1000);
        player("Bea", 1300);
        player("Cleo", 1100);

        api.perform(get("/api/ranking?page=1&size=2"))
                .andExpect(jsonPath("$[*].name", contains("Ada")));
        api.perform(get("/api/ranking?page=-1")).andExpect(status().isBadRequest());
    }

    @Test
    void theRankingCountsTheWins() throws Exception {
        Player ada = player("Ada", 1200);
        Match match = match(ada, player("Bea", 1000));
        api.perform(post("/api/matches/" + match.getId() + "/result?winner=" + ada.getId()));

        api.perform(get("/api/ranking")).andExpect(jsonPath("$[*].wins", contains(1, 0)));
    }

    @Test
    void aPlayerSeesTheirPosition() throws Exception {
        player("Ada", 1300);
        Player bea = player("Bea", 1000);

        api.perform(get("/api/players/" + bea.getId())).andExpect(jsonPath("$.position").value(2));
    }
}
