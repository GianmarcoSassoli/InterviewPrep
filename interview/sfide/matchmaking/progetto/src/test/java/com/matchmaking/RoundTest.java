package com.matchmaking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.matchmaking.model.Player;
import org.junit.jupiter.api.Test;

class RoundTest extends MatchmakingTest {

    @Test
    void playersOfTheSameLevelPlayTogether() throws Exception {
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1080);
        join(ada);
        join(bea);
        runRound();

        matchOf(bea)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.playerOne").value("Ada"))
                .andExpect(jsonPath("$.playerTwo").value("Bea"));
        api.perform(get("/api/lobby")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void theClosestOpponentIsChosen() throws Exception {
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1090);
        Player cleo = player("Cleo", 1020);
        join(ada);
        join(bea);
        join(cleo);
        runRound();

        matchOf(ada).andExpect(jsonPath("$.playerTwo").value("Cleo"));
        expectWaiting(bea);
    }

    @Test
    void distantPlayersMeetOnlyAfterAWhile() throws Exception {
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1200);
        join(ada);
        join(bea);
        runRound();
        expectWaiting(ada);

        waitMinutes(2);
        runRound();
        matchOf(ada).andExpect(jsonPath("$.playerTwo").value("Bea"));
    }

    @Test
    void whoIsAloneKeepsWaiting() throws Exception {
        Player ada = player("Ada", 1000);
        join(ada);
        waitMinutes(10);
        runRound();

        expectWaiting(ada);
        api.perform(get("/api/lobby")).andExpect(jsonPath("$.length()").value(1));
    }
}
