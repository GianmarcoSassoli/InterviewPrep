package com.matchmaking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.matchmaking.model.Player;
import jakarta.persistence.EntityManagerFactory;
import java.util.stream.IntStream;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class Ticket3HiddenTest extends MatchmakingTest {

    @Autowired EntityManagerFactory database;

    @Test
    void aPageDoesNotGetSlowerWithMorePlayers() throws Exception {
        players.saveAll(IntStream.range(0, 400).mapToObj(i -> new Player("P" + i, 800 + i)).toList());
        Statistics statistics = database.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        api.perform(get("/api/ranking?page=1&size=20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20))
                .andExpect(jsonPath("$[0].name").value("P379"))
                .andExpect(jsonPath("$[0].position").value(21));
        long queries = statistics.getPrepareStatementCount();
        long loaded = statistics.getEntityLoadCount();
        statistics.setStatisticsEnabled(false);
        assertThat(queries).isLessThan(100);
        assertThat(loaded).isLessThan(5_000);
    }

    @Test
    void whoHasTheSamePointsSharesThePosition() throws Exception {
        player("Ada", 1000);
        player("Bea", 1200);
        player("Cleo", 1100);
        player("Dora", 1200);
        player("Emma", 1100);
        api.perform(get("/api/ranking"))
                .andExpect(jsonPath("$[*].name", contains("Bea", "Dora", "Cleo", "Emma", "Ada")))
                .andExpect(jsonPath("$[*].position", contains(1, 1, 3, 3, 5)));
    }

    @Test
    void positionsGoOnInTheNextPages() throws Exception {
        for (int i = 0; i < 7; i++) {
            player("P" + i, i < 4 ? 1200 : 1100 - i);
        }
        api.perform(get("/api/ranking?page=1&size=3"))
                .andExpect(jsonPath("$[*].name", contains("P3", "P4", "P5")))
                .andExpect(jsonPath("$[*].position", contains(1, 5, 6)));
    }

    @Test
    void aMatchChangesTheRankingAtOnce() throws Exception {
        Player ada = player("Ada", 1000);
        Player bea = player("Bea", 1000);
        api.perform(get("/api/ranking")).andExpect(jsonPath("$[*].name", contains("Ada", "Bea")));
        long match = match(ada, bea).getId();
        api.perform(post("/api/matches/" + match + "/result?winner=" + bea.getId()));
        api.perform(get("/api/ranking"))
                .andExpect(jsonPath("$[*].name", contains("Bea", "Ada")))
                .andExpect(jsonPath("$[*].position", contains(1, 2)))
                .andExpect(jsonPath("$[*].wins", contains(1, 0)));
    }
}
