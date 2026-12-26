package com.videos;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LineTest extends VideosTest {

    @Test
    void whoComesFirstIsServedFirst() throws Exception {
        long party = upload(ada, "Party");
        long beach = upload(leo, "Beach");

        assertThat(next("M1")).isEqualTo(party);
        assertThat(next("M2")).isEqualTo(beach);
        assertThat(next("M3")).isNull();
    }
}
