package com.videos;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class Ticket3HiddenTest extends VideosTest {

    @Test
    void oldVideosDoNotMakeACustomerWait() throws Exception {
        for (int i = 0; i < 4; i++) {
            long old = upload(ada, "Old" + i);
            next("M1");
            tell("M1", old, "done");
        }
        long party = upload(ada, "Party");
        long beach = upload(leo, "Beach");
        assertThat(next("M1")).isEqualTo(party);
        assertThat(next("M2")).isEqualTo(beach);
    }

    @Test
    void whoUploadsALotLeavesRoomForTheOthers() throws Exception {
        long one = upload(ada, "One");
        long two = upload(ada, "Two");
        long three = upload(ada, "Three");
        long beach = upload(leo, "Beach");
        assertThat(next("M1")).isEqualTo(one);
        assertThat(next("M2")).isEqualTo(beach);
        assertThat(next("M3")).isEqualTo(two);
        tell("M2", beach, "done");
        assertThat(next("M2")).isEqualTo(three);
    }

    @Test
    void afterAProblemAVideoKeepsItsPlace() throws Exception {
        long party = upload(ada, "Party");
        next("M1");
        long lunch = upload(ada, "Lunch");
        long beach = upload(leo, "Beach");
        waitMinutes(1);
        tell("M1", party, "sign");
        tell("M1", party, "failed");
        assertThat(next("M2")).isEqualTo(party);
        assertThat(next("M3")).isEqualTo(beach);
        assertThat(next("M4")).isEqualTo(lunch);
    }
}
