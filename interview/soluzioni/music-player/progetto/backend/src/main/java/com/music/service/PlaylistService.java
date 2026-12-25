package com.music.service;

import com.music.dto.PlaylistView;
import com.music.dto.SongView;
import com.music.error.NotFoundException;
import com.music.model.Playlist;
import com.music.model.Song;
import com.music.repository.PlaylistRepository;
import com.music.repository.SongRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlaylistService {

    private final PlaylistRepository playlists;
    private final SongRepository songs;

    PlaylistService(PlaylistRepository playlists, SongRepository songs) {
        this.playlists = playlists;
        this.songs = songs;
    }

    public List<SongView> songs() {
        return songs.findAllByOrderByTitleAscArtistAsc().stream().map(Views::of).toList();
    }

    public List<PlaylistView> all() {
        return playlists.findAllByOrderByNameAsc().stream().map(Views::of).toList();
    }

    public PlaylistView create(String name) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Write a name");
        }
        return Views.of(playlists.save(new Playlist(name.strip())));
    }

    @Transactional
    public PlaylistView add(long playlistId, long songId) {
        Playlist playlist = find(playlistId);
        playlist.getSongs()
                .add(songs.findById(songId).orElseThrow(() -> new NotFoundException("Song", songId)));
        return Views.of(playlist);
    }

    @Transactional
    public PlaylistView remove(long playlistId, int position) {
        Playlist playlist = find(playlistId);
        check(position, playlist);
        playlist.getSongs().remove(position);
        return Views.of(playlist);
    }

    /** Takes a song from its place and puts it in another one. */
    @Transactional
    public PlaylistView move(long playlistId, int from, int to) {
        Playlist playlist = find(playlistId);
        check(from, playlist);
        check(to, playlist);
        List<Song> songs = playlist.getSongs();
        Song song = songs.remove(from);
        songs.add(to, song);
        return Views.of(playlist);
    }

    public Playlist find(long playlistId) {
        return playlists.findById(playlistId).orElseThrow(() -> new NotFoundException("Playlist", playlistId));
    }

    private void check(int position, Playlist playlist) {
        if (position < 0 || position >= playlist.getSongs().size()) {
            throw new IllegalArgumentException("There is no song in this place");
        }
    }
}
