package com.streaming;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.streaming.model.Account;
import com.streaming.model.Plan;
import com.streaming.model.Video;
import org.junit.jupiter.api.Test;

class ScreensTest extends StreamingTest {

    @Test
    void thePlanLimitsTheScreens() throws Exception {
        Account account = account(Plan.STANDARD, 10);
        Video film = film("The Lighthouse Keeper", 100);
        start(account, "tv", film).andExpect(status().isOk());
        start(account, "phone", film).andExpect(status().isOk());

        start(account, "tablet", film).andExpect(status().isConflict());
        read(account, "/screens").andExpect(jsonPath("$[*].device", contains("tv", "phone")));
    }

    @Test
    void aStoppedScreenLeavesItsPlace() throws Exception {
        Account account = account(Plan.BASIC, 10);
        Video film = film("The Lighthouse Keeper", 100);
        start(account, "tv", film);
        waitMinutes(1);
        signal(account, "tv").andExpect(status().isOk());
        stop(account, "tv");

        start(account, "phone", film).andExpect(status().isOk());
    }

    @Test
    void aDeviceThatIsNotWatchingSendsNoSignal() throws Exception {
        signal(account(Plan.BASIC, 10), "tv").andExpect(status().isNotFound());
    }
}
