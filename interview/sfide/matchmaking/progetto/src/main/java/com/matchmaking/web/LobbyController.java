package com.matchmaking.web;

import com.matchmaking.dto.WaitingPlayer;
import com.matchmaking.service.LobbyService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lobby")
class LobbyController {

    private final LobbyService lobby;

    LobbyController(LobbyService lobby) {
        this.lobby = lobby;
    }

    @GetMapping
    List<WaitingPlayer> waiting() {
        return lobby.waiting();
    }

    @PutMapping("/{playerId}")
    WaitingPlayer join(@PathVariable long playerId) {
        return lobby.join(playerId);
    }

    @DeleteMapping("/{playerId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void leave(@PathVariable long playerId) {
        lobby.leave(playerId);
    }
}
