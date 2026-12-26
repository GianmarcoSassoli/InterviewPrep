package com.matchmaking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.matchmaking.model.Match;
import com.matchmaking.model.Player;
import org.junit.jupiter.api.Test;

class ResultTest extends MatchmakingTest {

    @Test
    void theFavouriteWinsFewPoints() throws Exception {
        Player ada = player("Ada", 1400);
        Player bea = player("Bea", 1000);
        Match match = match(ada, bea);
        api.perform(post("/api/matches/" + match.getId() + "/result?winner=" + ada.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.winner").value("Ada"));

        assertThat(ratingOf(ada)).isEqualTo(1403);
        assertThat(ratingOf(bea)).isEqualTo(997);
    }

    @Test
    void whoLeavesLosesPoints() throws Exception {
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1400);
        Match match = match(ada, bea);
        api.perform(post("/api/matches/" + match.getId() + "/leave?player=" + ada.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.winner").value("Bea"));

        assertThat(ratingOf(ada)).isEqualTo(997);
        expectWaiting(ada);
    }

    @Test
    void theWinnerMustBeInTheMatch() throws Exception {
        Match match = match(player("Ada", 1000), player("Bea", 1000));
        Player cleo = player("Cleo", 1000);

        api.perform(post("/api/matches/" + match.getId() + "/result?winner=" + cleo.getId()))
                .andExpect(status().isBadRequest());
    }
}
