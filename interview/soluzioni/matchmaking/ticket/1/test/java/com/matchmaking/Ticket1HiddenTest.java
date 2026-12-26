package com.matchmaking;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.matchmaking.model.Player;
import org.junit.jupiter.api.Test;

class Ticket1HiddenTest extends MatchmakingTest {

    @Test
    void everyPossibleMatchStartsInTheSameRound() throws Exception {
        Player champion = player("Champion", 2400);
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1050);
        Player lonely = player("Lonely", 1900);
        Player cleo = player("Cleo", 1500);
        Player dora = player("Dora", 1450);
        for (Player p : new Player[] {champion, ada, bea, lonely, cleo, dora}) {
            join(p);
        }
        runRound();
        matchOf(ada).andExpect(status().isOk()).andExpect(jsonPath("$.playerTwo").value("Bea"));
        matchOf(cleo).andExpect(status().isOk()).andExpect(jsonPath("$.playerTwo").value("Dora"));
        expectWaiting(champion);
        expectWaiting(lonely);
    }

    @Test
    void whoHasWaitedLongCanPlayWithANewcomer() throws Exception {
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1290);
        join(ada);
        waitMinutes(4);
        join(bea);
        runRound();
        matchOf(ada).andExpect(status().isOk()).andExpect(jsonPath("$.playerTwo").value("Bea"));
    }

    @Test
    void theDistanceIsNeverMoreThanTheMaximum() throws Exception {
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1501);
        join(ada);
        join(bea);
        waitMinutes(45);
        runRound();
        expectWaiting(ada);
        expectWaiting(bea);
        join(player("Cleo", 1500));
        runRound();
        matchOf(ada).andExpect(status().isOk());
    }

    @Test
    void whoHasWaitedLongestGoesFirst() throws Exception {
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1050);
        Player cleo = player("Cleo", 1060);
        join(ada);
        waitMinutes(1);
        join(bea);
        waitMinutes(1);
        join(cleo);
        runRound();
        matchOf(ada).andExpect(status().isOk()).andExpect(jsonPath("$.playerTwo").value("Bea"));
        expectWaiting(cleo);
    }
}
