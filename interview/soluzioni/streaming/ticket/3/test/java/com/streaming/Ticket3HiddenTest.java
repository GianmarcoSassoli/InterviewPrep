package com.streaming;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.streaming.model.Account;
import com.streaming.model.Plan;
import com.streaming.model.Video;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket3HiddenTest extends StreamingTest {

    private Account account;
    private Video one;
    private Video two;
    private Video three;

    @BeforeEach
    void series() {
        account = account(Plan.BASIC, 10);
        two = episode("Harbour Street", 1, 2, 45);
        three = episode("Harbour Street", 2, 1, 50);
        one = episode("Harbour Street", 1, 1, 40);
    }

    private void expectEpisode(int season, int number, int minute) throws Exception {
        read(account, "/keep-watching")
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].season").value(season))
                .andExpect(jsonPath("$[0].number").value(number))
                .andExpect(jsonPath("$[0].minute").value(minute));
    }

    @Test
    void oldNewsDoNotCancelNewOnes() throws Exception {
        watched(account, one, 40, "2026-03-10T21:00");
        watched(account, one, 10, "2026-03-10T08:10").andExpect(status().isOk());
        expectEpisode(1, 2, 0);
        watched(account, one, 15, "2026-03-10T22:00");
        expectEpisode(1, 1, 15);
    }

    @Test
    void theCreditsDoNotCount() throws Exception {
        Video film = film("Snow", 90);
        watched(account, film, 87, "2026-03-09T20:00");
        read(account, "/keep-watching").andExpect(jsonPath("$.length()").value(0));
        watched(account, one, 37, "2026-03-10T20:00");
        expectEpisode(1, 2, 0);
        watched(account, two, 30, "2026-03-10T21:00");
        expectEpisode(1, 2, 30);
    }

    @Test
    void afterTheSeasonComesTheNextSeason() throws Exception {
        watched(account, two, 45, "2026-03-10T20:00");
        expectEpisode(2, 1, 0);
        watched(account, three, 50, "2026-03-10T21:00");
        read(account, "/keep-watching").andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void aSeriesAppearsOnce() throws Exception {
        watched(account, one, 12, "2026-03-08T20:00");
        watched(account, two, 20, "2026-03-09T20:00");
        expectEpisode(1, 2, 20);
        watched(account, film("Snow", 90), 5, "2026-03-10T20:00");
        read(account, "/keep-watching")
                .andExpect(jsonPath("$[*].show", contains("Snow", "Harbour Street")));
    }
}
