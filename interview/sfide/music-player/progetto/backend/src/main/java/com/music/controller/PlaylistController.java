package com.music.controller;

import com.music.dto.AddSong;
import com.music.dto.MoveSong;
import com.music.dto.NewPlaylist;
import com.music.dto.PlaylistView;
import com.music.dto.SongView;
import com.music.service.PlaylistService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class PlaylistController {

    private final PlaylistService playlists;

    PlaylistController(PlaylistService playlists) {
        this.playlists = playlists;
    }

    @GetMapping("/songs")
    List<SongView> songs() {
        return playlists.songs();
    }

    @GetMapping("/playlists")
    List<PlaylistView> all() {
        return playlists.all();
    }

    @PostMapping("/playlists")
    @ResponseStatus(HttpStatus.CREATED)
    PlaylistView create(@RequestBody NewPlaylist request) {
        return playlists.create(request.name());
    }

    @PostMapping("/playlists/{id}/songs")
    PlaylistView add(@PathVariable long id, @RequestBody AddSong request) {
        return playlists.add(id, request.songId());
    }

    @PutMapping("/playlists/{id}/songs/{position}")
    PlaylistView move(@PathVariable long id, @PathVariable int position, @RequestBody MoveSong request) {
        return playlists.move(id, position, request.to());
    }

    @DeleteMapping("/playlists/{id}/songs/{position}")
    PlaylistView remove(@PathVariable long id, @PathVariable int position) {
        return playlists.remove(id, position);
    }
}
