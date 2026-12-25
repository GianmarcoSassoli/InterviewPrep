package com.music.service;

import com.music.dto.HistoryView;
import com.music.dto.SongView;
import com.music.dto.TopSong;
import com.music.error.NotFoundException;
import com.music.model.Play;
import com.music.model.Song;
import com.music.repository.PlayRepository;
import com.music.repository.SongRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class HistoryService {

    private static final int TOP = 3;

    private final PlayRepository plays;
    private final SongRepository songs;
    private final RecentSongs recent;

    HistoryService(PlayRepository plays, SongRepository songs, RecentSongs recent) {
        this.plays = plays;
        this.songs = songs;
        this.recent = recent;
    }

    public HistoryView history() {
        List<SongView> latest = recent.latest().stream()
                .map(id -> songs.findById(id).orElseThrow(() -> new NotFoundException("Song", id)))
                .map(Views::of)
                .toList();
        return new HistoryView(latest, mostPlayed());
    }

    private List<TopSong> mostPlayed() {
        Map<String, List<Play>> playsOfSong =
                plays.findAll().stream().collect(Collectors.groupingBy(play -> play.getSong().getTitle()));
        return playsOfSong.values().stream()
                .map(this::count)
                .sorted(Comparator.comparingInt(TopSong::plays).reversed().thenComparing(TopSong::title))
                .limit(TOP)
                .toList();
    }

    private TopSong count(List<Play> playsOfOne) {
        Song song = playsOfOne.getFirst().getSong();
        return new TopSong(song.getTitle(), song.getArtist(), playsOfOne.size());
    }
}
