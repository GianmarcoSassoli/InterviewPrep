package com.music.dto;

import java.util.List;

public record HistoryView(List<SongView> recent, List<TopSong> mostPlayed) {
}
