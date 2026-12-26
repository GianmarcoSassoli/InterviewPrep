package com.videos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class Ticket2HiddenTest extends VideosTest {

    @Test
    void aLongVideoStaysWithItsMachine() throws Exception {
        long wedding = upload(ada, "Wedding");
        next("M1");
        for (int minute = 1; minute <= 30; minute++) {
            waitMinutes(1);
            tell("M1", wedding, "sign").andExpect(status().isOk());
            rescue.run();
            expectState(ada, wedding, "CONVERTING");
        }
        tell("M1", wedding, "done").andExpect(status().isOk());
        expectState(ada, wedding, "READY");
        expectNotices(ada, "Your video Wedding is ready");
    }

    @Test
    void afterThreeDeadMachinesTheCustomerIsTold() throws Exception {
        long party = upload(ada, "Party");
        for (int attempt = 1; attempt <= 3; attempt++) {
            assertThat(next("M" + attempt)).isEqualTo(party);
            waitMinutes(6);
            rescue.run();
        }
        expectState(ada, party, "FAILED");
        waitMinutes(6);
        rescue.run();
        assertThat(next("M4")).isNull();
        expectNotices(ada, "We could not convert your video Party");
    }

    @Test
    void theSignOfAnotherMachineDoesNotCount() throws Exception {
        long party = upload(ada, "Party");
        next("M1");
        waitMinutes(6);
        rescue.run();
        assertThat(next("M2")).isEqualTo(party);
        waitMinutes(4);
        tell("M1", party, "sign");
        waitMinutes(3);
        rescue.run();
        expectState(ada, party, "WAITING");
    }
}
