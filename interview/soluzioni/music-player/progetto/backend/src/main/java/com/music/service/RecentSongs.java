package com.music.service;

import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.stereotype.Component;

/** Remembers the last five songs that were played. */
@Component
public class RecentSongs {

    private static final int MAX = 5;

    private final LinkedHashSet<Long> songs = new LinkedHashSet<>();

    public synchronized void played(Long songId) {
        songs.remove(songId);
        songs.add(songId);
        if (songs.size() > MAX) {
            songs.removeFirst();
        }
    }

    /** The last song comes first. */
    public synchronized List<Long> latest() {
        return List.copyOf(songs.reversed());
    }

    public synchronized void clear() {
        songs.clear();
    }
}
