package com.matchmaking.service;

import com.matchmaking.dto.MatchView;
import com.matchmaking.model.Match;
import com.matchmaking.model.Player;
import com.matchmaking.repository.MatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Closes the matches and moves the points. */
@Service
public class ResultService {

    private final MatchRepository matches;
    private final PointsCalculator points;

    public ResultService(MatchRepository matches, PointsCalculator points) {
        this.matches = matches;
        this.points = points;
    }

    /** The app of a player tells who has won. */
    @Transactional
    public MatchView report(long matchId, long winnerId) {
        Match match = matches.findById(matchId).orElseThrow();
        return close(match, match.player(winnerId));
    }

    /** A player leaves before the end. */
    @Transactional
    public MatchView leave(long matchId, long playerId) {
        Match match = matches.findById(matchId).orElseThrow();
        Player leaver = match.player(playerId);
        Player other = match.opponentOf(leaver);
        leaver.addPoints(-points.forWin(other.getRating(), leaver.getRating()));
        match.setWinner(other);
        return MatchView.of(match);
    }

    private MatchView close(Match match, Player winner) {
        Player loser = match.opponentOf(winner);
        winner.addPoints(points.forWin(winner.getRating(), loser.getRating()));
        loser.addPoints(-points.forWin(winner.getRating(), loser.getRating()));
        match.setWinner(winner);
        return MatchView.of(match);
    }
}
