package com.videos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class MachineTest extends VideosTest {

    @Test
    void aMachineConvertsAVideoAndTheCustomerIsTold() throws Exception {
        long party = upload(ada, "Party");
        expectState(ada, party, "WAITING");

        assertThat(next("M1")).isEqualTo(party);
        expectState(ada, party, "CONVERTING");
        tell("M1", party, "sign").andExpect(status().isOk());
        tell("M1", party, "done").andExpect(status().isOk());
        expectState(ada, party, "READY");
        expectNotices(ada, "Your video Party is ready");
    }

    @Test
    void withoutVideosThereIsNothingToDo() throws Exception {
        api.perform(post("/api/machines/M1/next")).andExpect(status().isNoContent());
    }

    @Test
    void aFailedVideoIsTriedThreeTimes() throws Exception {
        long party = upload(ada, "Party");
        for (int attempt = 1; attempt <= 3; attempt++) {
            assertThat(next("M" + attempt)).isEqualTo(party);
            tell("M" + attempt, party, "failed");
        }

        assertThat(next("M4")).isNull();
        expectState(ada, party, "FAILED");
        expectNotices(ada, "We could not convert your video Party");
    }

    @Test
    void theVideoOfADeadMachineIsTakenBack() throws Exception {
        long party = upload(ada, "Party");
        next("M1");
        waitMinutes(3);
        rescue.run();
        expectState(ada, party, "CONVERTING");

        waitMinutes(3);
        rescue.run();
        expectState(ada, party, "WAITING");
        assertThat(next("M2")).isEqualTo(party);
    }
}
