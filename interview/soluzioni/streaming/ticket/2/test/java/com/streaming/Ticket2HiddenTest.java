package com.streaming;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.streaming.model.Account;
import com.streaming.model.Plan;
import com.streaming.model.Video;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest extends StreamingTest {

    private Account account;
    private Video cartoon;
    private Video film;

    @BeforeEach
    void home() {
        account = account(Plan.BASIC, 10);
        cartoon = film("Ducks", 20);
        film = film("Snow", 90);
    }

    @Test
    void aDeviceTurnedOffLeavesItsPlace() throws Exception {
        start(account, "tablet", cartoon);
        waitMinutes(5);
        read(account, "/screens").andExpect(jsonPath("$.length()").value(0));
        start(account, "tv", film).andExpect(status().isOk());
        read(account, "/screens").andExpect(jsonPath("$[*].device", contains("tv")));
    }

    @Test
    void aDeviceThatSendsSignalsKeepsItsPlace() throws Exception {
        start(account, "tablet", cartoon);
        for (int minute = 1; minute <= 10; minute++) {
            waitMinutes(1);
            signal(account, "tablet").andExpect(status().isOk());
        }
        start(account, "tv", film).andExpect(status().isConflict());
    }

    @Test
    void theSameDeviceCanStartAnotherFilm() throws Exception {
        start(account, "tv", cartoon).andExpect(status().isOk());
        waitMinutes(1);
        start(account, "tv", film).andExpect(status().isOk());
        read(account, "/screens").andExpect(jsonPath("$[*].show", contains("Snow")));
    }

    @Test
    void whoComesBackNeedsAFreePlace() throws Exception {
        start(account, "tablet", cartoon);
        waitMinutes(5);
        start(account, "tv", film).andExpect(status().isOk());
        signal(account, "tablet").andExpect(status().isConflict());
        read(account, "/screens").andExpect(jsonPath("$[*].device", contains("tv")));
        stop(account, "tv");
        signal(account, "tablet").andExpect(status().isOk());
        read(account, "/screens").andExpect(jsonPath("$[*].device", contains("tablet")));
    }
}
