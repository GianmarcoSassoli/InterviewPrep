package com.music.dto;

import java.util.List;

public record PlaylistView(Long id, String name, String length, List<SongView> songs) {
}
