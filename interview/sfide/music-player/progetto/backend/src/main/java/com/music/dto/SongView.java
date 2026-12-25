package com.music.dto;

/** The length is in minutes and seconds, like 3:05. */
public record SongView(Long id, String title, String artist, String length) {
}
