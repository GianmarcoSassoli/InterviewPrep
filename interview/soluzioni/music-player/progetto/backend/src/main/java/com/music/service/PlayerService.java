package com.music.service;

import com.music.dto.PlayerView;
import com.music.error.ConflictException;
import com.music.model.Play;
import com.music.model.Song;
import com.music.repository.PlayRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The player of the living room. There is only one, and it goes around the songs for ever. */
@Service
public class PlayerService {

    private final PlaylistService playlists;
    private final PlayRepository plays;
    private final RecentSongs recent;
    private List<Song> queue = List.of();
    private int current;

    PlayerService(PlaylistService playlists, PlayRepository plays, RecentSongs recent) {
        this.playlists = playlists;
        this.plays = plays;
        this.recent = recent;
    }

    /** Plays a playlist from the first song, in its order or mixed up. */
    @Transactional
    public PlayerView start(long playlistId, boolean shuffle) {
        List<Song> songs = new ArrayList<>(playlists.find(playlistId).getSongs());
        if (songs.isEmpty()) {
            throw new ConflictException("This playlist is empty");
        }
        if (shuffle) {
            Collections.shuffle(songs);
        }
        queue = songs;
        return play(0);
    }

    @Transactional
    public PlayerView next() {
        checkPlaying();
        return play((current + 1) % queue.size());
    }

    @Transactional
    public PlayerView previous() {
        checkPlaying();
        return play(Math.floorMod(current - 1, queue.size()));
    }

    /** What is playing now, or nothing. */
    public Optional<PlayerView> now() {
        return queue.isEmpty() ? Optional.empty() : Optional.of(view());
    }

    public void stop() {
        queue = List.of();
    }

    private PlayerView play(int position) {
        current = position;
        Song song = queue.get(position);
        plays.save(new Play(song, Instant.now()));
        recent.played(song.getId());
        return view();
    }

    private void checkPlaying() {
        if (queue.isEmpty()) {
            throw new ConflictException("Choose a playlist first");
        }
    }

    private PlayerView view() {
        return new PlayerView(Views.of(queue.get(current)), current + 1, queue.size());
    }
}
