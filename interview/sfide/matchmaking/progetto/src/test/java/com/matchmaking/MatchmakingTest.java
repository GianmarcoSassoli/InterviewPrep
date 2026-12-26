package com.matchmaking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.matchmaking.model.Match;
import com.matchmaking.model.Player;
import com.matchmaking.repository.LobbyRepository;
import com.matchmaking.repository.MatchRepository;
import com.matchmaking.repository.NewsRepository;
import com.matchmaking.repository.PlayerRepository;
import com.matchmaking.service.MatchmakingService;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Starts the application empty. Rounds run only when a test calls {@link #runRound()}. */
@SpringBootTest(properties = "matchmaking.rounds=-")
@AutoConfigureMockMvc
@Import(TestClock.class)
abstract class MatchmakingTest {

    @Autowired MockMvc api;
    @Autowired TestClock clock;
    @Autowired MatchmakingService matchmaking;
    @Autowired PlayerRepository players;
    @Autowired LobbyRepository lobby;
    @Autowired MatchRepository matches;
    @Autowired NewsRepository news;

    @BeforeEach
    void startEmpty() {
        lobby.deleteAll();
        matches.deleteAll();
        players.deleteAll();
        news.deleteAll();
        clock.reset();
    }

    Player player(String name, int rating) {
        return players.save(new Player(name, rating));
    }

    int ratingOf(Player player) {
        return players.findById(player.getId()).orElseThrow().getRating();
    }

    ResultActions join(Player player) throws Exception {
        return api.perform(put("/api/lobby/" + player.getId()));
    }

    void waitMinutes(int minutes) {
        clock.advance(Duration.ofMinutes(minutes));
    }

    void runRound() {
        matchmaking.runRound();
    }

    ResultActions matchOf(Player player) throws Exception {
        return api.perform(get("/api/players/" + player.getId() + "/match"));
    }

    void expectWaiting(Player player) throws Exception {
        matchOf(player).andExpect(status().isNotFound());
    }

    /** A match between two players that has just started. */
    Match match(Player one, Player two) {
        return matches.save(new Match(one, two, clock.instant()));
    }
}
