package com.music.controller;

import com.music.dto.HistoryView;
import com.music.dto.PlayerView;
import com.music.service.HistoryService;
import com.music.service.PlayerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class PlayerController {

    private final PlayerService player;
    private final HistoryService history;

    PlayerController(PlayerService player, HistoryService history) {
        this.player = player;
        this.history = history;
    }

    @GetMapping("/player")
    PlayerView now() {
        return player.now().orElse(null);
    }

    @PostMapping("/player/start")
    PlayerView start(@RequestParam long playlist, @RequestParam boolean shuffle) {
        return player.start(playlist, shuffle);
    }

    @PostMapping("/player/next")
    PlayerView next() {
        return player.next();
    }

    @PostMapping("/player/previous")
    PlayerView previous() {
        return player.previous();
    }

    @GetMapping("/history")
    HistoryView history() {
        return history.history();
    }
}
