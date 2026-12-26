package com.streaming;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.streaming.model.Account;
import com.streaming.model.Plan;
import com.streaming.model.Video;
import org.junit.jupiter.api.Test;

class KeepWatchingTest extends StreamingTest {

    @Test
    void peopleGoOnFromWhereTheyStopped() throws Exception {
        Account account = account(Plan.BASIC, 10);
        Video film = film("The Lighthouse Keeper", 100);
        watched(account, film, 30, "2026-03-10T20:30").andExpect(status().isOk());
        watched(account, film, 42, "2026-03-10T20:42");

        read(account, "/keep-watching")
                .andExpect(jsonPath("$[*].show", contains("The Lighthouse Keeper")))
                .andExpect(jsonPath("$[*].minute", contains(42)));
    }

    @Test
    void afterAnEpisodeComesTheNextOne() throws Exception {
        Account account = account(Plan.BASIC, 10);
        Video first = episode("Harbour Street", 1, 1, 40);
        episode("Harbour Street", 1, 2, 45);
        watched(account, first, 40, "2026-03-10T20:40");

        read(account, "/keep-watching")
                .andExpect(jsonPath("$[*].number", contains(2)))
                .andExpect(jsonPath("$[*].minute", contains(0)));
    }

    @Test
    void theLastShowComesFirst() throws Exception {
        Account account = account(Plan.BASIC, 10);
        watched(account, film("Snow", 90), 10, "2026-03-09T20:00");
        watched(account, film("Rain", 90), 10, "2026-03-10T20:00");

        read(account, "/keep-watching").andExpect(jsonPath("$[*].show", contains("Rain", "Snow")));
    }
}
