package com.music.dto;

/** What is playing now, and its place among all the songs. */
public record PlayerView(SongView song, int number, int songs) {
}
