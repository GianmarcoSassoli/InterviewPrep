package com.matchmaking.web;

import com.matchmaking.dto.MatchView;
import com.matchmaking.dto.PlayerView;
import com.matchmaking.error.ConflictException;
import com.matchmaking.model.Player;
import com.matchmaking.repository.MatchRepository;
import com.matchmaking.repository.PlayerRepository;
import com.matchmaking.service.RankingService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players")
class PlayerController {

    record NewPlayer(String name) {}

    private final PlayerRepository players;
    private final MatchRepository matches;
    private final RankingService ranking;

    PlayerController(PlayerRepository players, MatchRepository matches, RankingService ranking) {
        this.players = players;
        this.matches = matches;
        this.ranking = ranking;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PlayerView create(@RequestBody NewPlayer request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException("A player needs a name");
        }
        if (players.existsByName(request.name())) {
            throw new ConflictException("The name " + request.name() + " is taken");
        }
        return view(players.save(new Player(request.name(), Player.FIRST_RATING)));
    }

    @GetMapping("/{id}")
    PlayerView get(@PathVariable long id) {
        return view(players.findById(id).orElseThrow());
    }

    /** The match the player is playing now. */
    @GetMapping("/{id}/match")
    MatchView currentMatch(@PathVariable long id) {
        return matches.findBeingPlayedBy(id).stream().findFirst().map(MatchView::of).orElseThrow();
    }

    private PlayerView view(Player player) {
        return new PlayerView(
                player.getId(), player.getName(), player.getRating(), ranking.positionOf(player));
    }
}
