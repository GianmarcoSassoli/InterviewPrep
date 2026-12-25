package com.music;

import static org.assertj.core.api.Assertions.assertThat;

import com.music.service.RecentSongs;
import org.junit.jupiter.api.Test;

class RecentSongsTest {

    private final RecentSongs recent = new RecentSongs();

    @Test
    void theLastSongComesFirst() {
        listen(1, 2, 3);

        assertThat(recent.latest()).containsExactly(3L, 2L, 1L);
    }

    @Test
    void onlyFiveSongsAreRemembered() {
        listen(1, 2, 3, 4, 5, 6);

        assertThat(recent.latest()).containsExactly(6L, 5L, 4L, 3L, 2L);
    }

    @Test
    void aSongPlayedAgainComesBackToTheTop() {
        listen(1, 2, 3, 1);

        assertThat(recent.latest()).containsExactly(1L, 3L, 2L);
    }

    private void listen(long... songIds) {
        for (long songId : songIds) {
            recent.played(songId);
        }
    }
}
