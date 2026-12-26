package com.matchmaking.service;

import com.matchmaking.dto.RankingRow;
import com.matchmaking.model.Player;
import com.matchmaking.repository.MatchRepository;
import com.matchmaking.repository.PlayerRepository;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.data.domain.PageRequest;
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
        List<Player> found =
                players.findAllByOrderByRatingDescNameAsc(PageRequest.of(page, size));
        return IntStream.range(0, found.size())
                .mapToObj(i -> row(found.get(i), (long) page * size + i + 1))
                .toList();
    }

    /** Players with the same rating share the same position. */
    public long positionOf(Player player) {
        return 1 + players.countByRatingGreaterThan(player.getRating());
    }

    private RankingRow row(Player player, long position) {
        return new RankingRow(
                position,
                player.getName(),
                player.getRating(),
                matches.countByWinnerId(player.getId()));
    }
}
