package com.matchmaking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.matchmaking.model.Match;
import com.matchmaking.model.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest extends MatchmakingTest {

    private static final int REQUESTS = 6;

    @Test
    void manyRequestsTogetherGiveOnePlace() throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(REQUESTS)) {
            for (int round = 1; round <= 25; round++) {
                Player player = player("Player " + round, 1000);
                CyclicBarrier together = new CyclicBarrier(REQUESTS);
                List<Future<Integer>> answers = new ArrayList<>();
                for (int i = 0; i < REQUESTS; i++) {
                    answers.add(pool.submit(() -> {
                        together.await();
                        return api.perform(put("/api/lobby/" + player.getId()))
                                .andReturn().getResponse().getStatus();
                    }));
                }
                for (Future<Integer> answer : answers) {
                    assertThat(answer.get()).isLessThan(500);
                }
                api.perform(get("/api/lobby")).andExpect(jsonPath("$.length()").value(round));
            }
        }
    }

    @Test
    void whoIsPlayingCannotWaitForAnotherMatch() throws Exception {
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1000);
        match(ada, bea);
        join(ada).andExpect(status().isConflict());
        join(bea).andExpect(status().isConflict());
        api.perform(get("/api/lobby")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void afterTheMatchTheyCanPlayAgain() throws Exception {
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1000);
        Match match = match(ada, bea);
        api.perform(post("/api/matches/" + match.getId() + "/result?winner=" + ada.getId()));
        join(ada).andExpect(status().isOk());
        join(bea).andExpect(status().isOk());
        api.perform(get("/api/lobby")).andExpect(jsonPath("$.length()").value(2));
    }
}
