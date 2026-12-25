package com.music;

import com.music.model.Play;
import com.music.model.Playlist;
import com.music.model.Song;
import com.music.repository.PlayRepository;
import com.music.repository.PlaylistRepository;
import com.music.repository.SongRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("music.sample-data")
class SampleData implements CommandLineRunner {

    private final SongRepository songs;
    private final PlaylistRepository playlists;
    private final PlayRepository plays;

    SampleData(SongRepository songs, PlaylistRepository playlists, PlayRepository plays) {
        this.songs = songs;
        this.playlists = playlists;
        this.plays = plays;
    }

    @Override
    public void run(String... args) {
        Song sunrise = song("Sunrise", "The Paper Boats", 205);
        Song blueRoom = song("Blue Room", "Lena Fox", 187);
        Song home = song("Home", "Lena Fox", 241);
        Song otherHome = song("Home", "Night Buses", 198);
        Song summer = song("Last Summer", "Night Buses", 222);
        Song rain = song("Rain on Sunday", "Anna Kole", 263);
        Song dance = song("Dance With Me", "Radio Tokyo", 184);
        song("Two Coffees", "Anna Kole", 171);

        playlist("Party", dance, blueRoom, summer, sunrise, home);
        playlist("Sunday morning", rain, otherHome, sunrise);

        listen(sunrise, 4);
        listen(home, 3);
        listen(otherHome, 2);
        listen(dance, 3);
    }

    private Song song(String title, String artist, int seconds) {
        return songs.save(new Song(title, artist, seconds));
    }

    private void playlist(String name, Song... content) {
        Playlist playlist = new Playlist(name);
        playlist.getSongs().addAll(List.of(content));
        playlists.save(playlist);
    }

    private void listen(Song song, int times) {
        for (int i = 0; i < times; i++) {
            plays.save(new Play(song, Instant.now()));
        }
    }
}
