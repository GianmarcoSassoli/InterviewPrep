package com.matchmaking.service;

import com.matchmaking.dto.WaitingPlayer;
import com.matchmaking.error.ConflictException;
import com.matchmaking.model.LobbyEntry;
import com.matchmaking.model.Player;
import com.matchmaking.repository.LobbyRepository;
import com.matchmaking.repository.MatchRepository;
import com.matchmaking.repository.PlayerRepository;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class LobbyService {

    private final LobbyRepository lobby;
    private final PlayerRepository players;
    private final MatchRepository matches;
    private final Clock clock;

    public LobbyService(
            LobbyRepository lobby, PlayerRepository players, MatchRepository matches, Clock clock) {
        this.lobby = lobby;
        this.players = players;
        this.matches = matches;
        this.clock = clock;
    }

    /** Puts a player in line. A player who is already waiting keeps the same place. */
    public WaitingPlayer join(long playerId) {
        Player player = players.findById(playerId).orElseThrow();
        if (matches.existsByPlayerOneIdOrPlayerTwoId(playerId, playerId)) {
            throw new ConflictException(player.getName() + " is already playing");
        }
        Optional<LobbyEntry> waiting = lobby.findFirstByPlayerId(playerId);
        if (waiting.isPresent()) {
            return WaitingPlayer.of(waiting.get());
        }
        try {
            return WaitingPlayer.of(lobby.save(new LobbyEntry(player, clock.instant())));
        } catch (DataIntegrityViolationException e) {
            // Another request of the same player got here first.
            return WaitingPlayer.of(lobby.findFirstByPlayerId(playerId).orElseThrow(() -> e));
        }
    }

    public void leave(long playerId) {
        lobby.findFirstByPlayerId(playerId).ifPresent(lobby::delete);
    }

    public List<WaitingPlayer> waiting() {
        return lobby.findAllByOrderBySinceAscIdAsc().stream().map(WaitingPlayer::of).toList();
    }
}
