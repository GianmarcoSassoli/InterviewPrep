package com.music;

import com.music.dto.SongView;
import com.music.model.Playlist;
import com.music.model.Song;
import com.music.repository.PlayRepository;
import com.music.repository.PlaylistRepository;
import com.music.repository.SongRepository;
import com.music.service.PlayerService;
import com.music.service.PlaylistService;
import com.music.service.RecentSongs;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with a playlist of three songs: A, B and C. */
@SpringBootTest(properties = "music.sample-data=false")
abstract class MusicTest {

    @Autowired SongRepository songs;
    @Autowired PlaylistRepository playlistRepository;
    @Autowired PlayRepository plays;
    @Autowired RecentSongs recent;
    @Autowired PlaylistService playlists;
    @Autowired PlayerService player;

    long party;

    @BeforeEach
    void silence() {
        player.stop();
        recent.clear();
        plays.deleteAll();
        playlistRepository.deleteAll();
        songs.deleteAll();
        party = playlist("Party", song("A"), song("B"), song("C"));
    }

    /** A song of one minute and five seconds. */
    Song song(String title) {
        return songs.save(new Song(title, "Lena Fox", 65));
    }

    long playlist(String name, Song... content) {
        Playlist playlist = new Playlist(name);
        playlist.getSongs().addAll(List.of(content));
        return playlistRepository.save(playlist).getId();
    }

    List<String> titles(long playlistId) {
        return playlists.all().stream()
                .filter(playlist -> playlist.id() == playlistId)
                .flatMap(playlist -> playlist.songs().stream())
                .map(SongView::title)
                .toList();
    }
}
