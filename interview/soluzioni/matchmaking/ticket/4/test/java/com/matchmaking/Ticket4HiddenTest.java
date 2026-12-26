package com.matchmaking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.matchmaking.model.Player;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class Ticket4HiddenTest extends MatchmakingTest {

    private Player ada;
    private Player bea;
    private long match;

    private void start(int adaRating, int beaRating) {
        ada = player("Ada", adaRating);
        bea = player("Bea", beaRating);
        match = match(ada, bea).getId();
    }

    private ResultActions wins(Player player) throws Exception {
        return api.perform(post("/api/matches/" + match + "/result?winner=" + player.getId()));
    }

    private ResultActions leaves(Player player) throws Exception {
        return api.perform(post("/api/matches/" + match + "/leave?player=" + player.getId()));
    }

    private void expectRatings(int adaRating, int beaRating) {
        assertThat(ratingOf(ada)).isEqualTo(adaRating);
        assertThat(ratingOf(bea)).isEqualTo(beaRating);
    }

    @Test
    void theSameResultCountsOnce() throws Exception {
        start(1400, 1000);
        wins(ada).andExpect(status().isOk());
        wins(ada).andExpect(status().isOk());
        expectRatings(1403, 997);
    }

    @Test
    void aDifferentResultIsRefused() throws Exception {
        start(1400, 1000);
        wins(ada).andExpect(status().isOk());
        wins(bea).andExpect(status().isConflict());
        expectRatings(1403, 997);
    }

    @Test
    void whoStaysWinsThePointsOfWhoLeaves() throws Exception {
        start(1000, 1000);
        leaves(ada).andExpect(status().isOk());
        expectRatings(984, 1016);
        wins(bea).andExpect(status().isOk());
        expectRatings(984, 1016);
    }

    @Test
    void theWinnerGetsWhatTheLoserLoses() throws Exception {
        start(1000, 1200);
        wins(ada).andExpect(status().isOk());
        expectRatings(1024, 1176);
    }
}
