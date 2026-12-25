package com.music.service;

import com.music.dto.PlaylistView;
import com.music.dto.SongView;
import com.music.model.Playlist;
import com.music.model.Song;
import java.util.List;

/** From the entities to what the page shows. */
final class Views {

    private Views() {
    }

    static SongView of(Song song) {
        return new SongView(song.getId(), song.getTitle(), song.getArtist(), length(song.getSeconds()));
    }

    static PlaylistView of(Playlist playlist) {
        int seconds = playlist.getSongs().stream().mapToInt(Song::getSeconds).sum();
        List<SongView> songs = playlist.getSongs().stream().map(Views::of).toList();
        return new PlaylistView(playlist.getId(), playlist.getName(), length(seconds), songs);
    }

    private static String length(int seconds) {
        return "%d:%02d".formatted(seconds / 60, seconds % 60);
    }
}
