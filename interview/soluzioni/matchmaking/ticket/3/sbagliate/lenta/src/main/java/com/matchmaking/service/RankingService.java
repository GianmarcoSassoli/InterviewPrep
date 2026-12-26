package com.matchmaking.service;

import com.matchmaking.dto.RankingRow;
import com.matchmaking.model.Player;
import com.matchmaking.repository.MatchRepository;
import com.matchmaking.repository.PlayerRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/** The players from the strongest to the weakest. */
@Service
public class RankingService {

    private final PlayerRepository players;
    private final MatchRepository matches;

    public RankingService(PlayerRepository players, MatchRepository matches) {
        this.players = players;
        this.matches = matches;
    }

    /** One page of the ranking. The first page is number 0. */
    public List<RankingRow> page(int page, int size) {
        return players.findAll().stream()
                .map(this::row)
                .sorted(Comparator.comparing(RankingRow::position).thenComparing(RankingRow::name))
                .skip((long) page * size)
                .limit(size)
                .toList();
    }

    /** Players with the same rating share the same position. */
    public long positionOf(Player player) {
        return 1 + players.findAll().stream()
                .filter(other -> other.getRating() > player.getRating())
                .count();
    }

    private RankingRow row(Player player) {
        return new RankingRow(
                positionOf(player),
                player.getName(),
                player.getRating(),
                matches.countByWinnerId(player.getId()));
    }
}
