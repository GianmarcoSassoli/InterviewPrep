package com.league.service;

import com.league.dto.MatchView;
import com.league.dto.NewMatch;
import com.league.dto.NewResult;
import com.league.error.ConflictException;
import com.league.error.NotFoundException;
import com.league.model.Match;
import com.league.model.Team;
import com.league.repository.MatchRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MatchService {

    private final MatchRepository matches;
    private final TeamService teams;
    private final StandingsService standings;

    MatchService(MatchRepository matches, TeamService teams, StandingsService standings) {
        this.matches = matches;
        this.teams = teams;
        this.standings = standings;
    }

    public List<MatchView> all() {
        return matches.findAllByOrderByDayAscIdAsc().stream().map(this::view).toList();
    }

    public MatchView plan(NewMatch request) {
        if (request.homeId().equals(request.awayId())) {
            throw new IllegalArgumentException("Choose two different teams");
        }
        Team home = teams.find(request.homeId());
        Team away = teams.find(request.awayId());
        for (Match match : matches.findByDay(request.day())) {
            boolean homeIsBusy = match.getHome().getId().equals(home.getId());
            boolean awayIsBusy = match.getAway().getId().equals(away.getId());
            if (homeIsBusy || awayIsBusy) {
                throw new ConflictException("One of the teams already plays on " + request.day());
            }
        }
        return view(matches.save(new Match(home, away, request.day())));
    }

    /** Writes the result of a match, or corrects it. */
    public MatchView setResult(long matchId, NewResult result) {
        if (result.homeGoals() < 0 || result.awayGoals() < 0) {
            throw new IllegalArgumentException("The goals cannot be less than zero");
        }
        Match match = matches.findById(matchId).orElseThrow(() -> new NotFoundException("Match", matchId));
        if (!match.isPlayed()) {
            standings.refresh();
        }
        match.setResult(result.homeGoals(), result.awayGoals());
        matches.save(match);
        return view(match);
    }

    private MatchView view(Match match) {
        return new MatchView(
                match.getId(),
                match.getDay(),
                match.getHome().getName(),
                match.getAway().getName(),
                match.getHomeGoals(),
                match.getAwayGoals());
    }
}
