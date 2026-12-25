package com.music;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.music.dto.PlaylistView;
import org.junit.jupiter.api.Test;

class PlaylistServiceTest extends MusicTest {

    @Test
    void aNewSongIsTheLastOne() {
        playlists.add(party, song("D").getId());

        assertThat(titles(party)).containsExactly("A", "B", "C", "D");
    }

    @Test
    void aSongCanMoveUp() {
        playlists.move(party, 2, 0);

        assertThat(titles(party)).containsExactly("C", "A", "B");
    }

    @Test
    void aSongCanMoveDown() {
        playlists.move(party, 0, 2);

        assertThat(titles(party)).containsExactly("B", "C", "A");
    }

    @Test
    void aSongCanBeRemoved() {
        playlists.remove(party, 1);

        assertThat(titles(party)).containsExactly("A", "C");
    }

    @Test
    void thereIsNoFourthSong() {
        assertThatThrownBy(() -> playlists.move(party, 0, 3)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void theLengthIsTheOneOfAllTheSongs() {
        PlaylistView playlist = playlists.all().getFirst();

        assertThat(playlist.length()).isEqualTo("3:15");
        assertThat(playlist.songs().getFirst().length()).isEqualTo("1:05");
    }
}
