package com.music;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.music.error.ConflictException;
import com.music.model.Song;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class PlayerServiceTest extends MusicTest {

    @Test
    void afterTheLastSongTheFirstOneStartsAgain() {
        player.start(party, false);

        assertThat(player.next().song().title()).isEqualTo("B");
        assertThat(player.next().song().title()).isEqualTo("C");
        assertThat(player.next().song().title()).isEqualTo("A");
    }

    @Test
    void beforeTheFirstSongThereIsTheLastOne() {
        player.start(party, false);

        assertThat(player.previous().song().title()).isEqualTo("C");
    }

    @Test
    void anEmptyPlaylistDoesNotPlay() {
        long empty = playlist("Empty");

        assertThatThrownBy(() -> player.start(empty, false)).isInstanceOf(ConflictException.class);
    }

    @Test
    void mixedUpTheSongsAreAlwaysTheSame() {
        List<String> played = new ArrayList<>();
        played.add(player.start(party, true).song().title());
        played.add(player.next().song().title());
        played.add(player.next().song().title());

        assertThat(played).containsExactlyInAnyOrder("A", "B", "C");
    }

    @Test
    void thePlaylistKeepsItsOrder() {
        Song[] many = IntStream.range(10, 40).mapToObj(number -> song("Song " + number)).toArray(Song[]::new);
        long longParty = playlist("Long party", many);
        List<String> before = titles(longParty);

        player.start(longParty, true);

        assertThat(titles(longParty)).isEqualTo(before);
    }
}
