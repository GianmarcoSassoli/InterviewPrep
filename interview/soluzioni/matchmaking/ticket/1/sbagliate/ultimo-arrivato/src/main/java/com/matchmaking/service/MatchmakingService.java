package com.matchmaking.service;

import com.matchmaking.model.LobbyEntry;
import com.matchmaking.model.Match;
import com.matchmaking.repository.LobbyRepository;
import com.matchmaking.repository.MatchRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Puts together the players in the lobby. Who has waited longest chooses first. */
@Service
public class MatchmakingService {

    private final LobbyRepository lobby;
    private final MatchRepository matches;
    private final RatingRange range;
    private final Clock clock;

    public MatchmakingService(
            LobbyRepository lobby, MatchRepository matches, RatingRange range, Clock clock) {
        this.lobby = lobby;
        this.matches = matches;
        this.range = range;
        this.clock = clock;
    }

    @Scheduled(cron = "${matchmaking.rounds}")
    @Transactional
    public void runRound() {
        Instant now = clock.instant();
        List<LobbyEntry> waiting = new ArrayList<>(lobby.findAllByOrderBySinceAscIdAsc());
        waiting.sort(Comparator.comparing(LobbyEntry::getSince).reversed());
        while (waiting.size() > 1) {
            LobbyEntry first = waiting.removeFirst();
            Optional<LobbyEntry> opponent = closestOpponent(first, waiting, now);
            if (opponent.isEmpty()) {
                continue;
            }
            waiting.remove(opponent.get());
            startMatch(first, opponent.get(), now);
        }
    }

    private Optional<LobbyEntry> closestOpponent(
            LobbyEntry player, List<LobbyEntry> others, Instant now) {
        return others.stream()
                .filter(other -> canPlay(player, other, now))
                .min(Comparator.comparingInt(other -> distance(player, other)));
    }

    private boolean canPlay(LobbyEntry one, LobbyEntry two, Instant now) {
        return distance(one, two) <= Math.max(rangeOf(one, now), rangeOf(two, now));
    }

    private int rangeOf(LobbyEntry entry, Instant now) {
        return range.after(Duration.between(entry.getSince(), now));
    }

    private int distance(LobbyEntry one, LobbyEntry two) {
        return Math.abs(one.getPlayer().getRating() - two.getPlayer().getRating());
    }

    private void startMatch(LobbyEntry one, LobbyEntry two, Instant now) {
        matches.save(new Match(one.getPlayer(), two.getPlayer(), now));
        lobby.delete(one);
        lobby.delete(two);
    }
}
