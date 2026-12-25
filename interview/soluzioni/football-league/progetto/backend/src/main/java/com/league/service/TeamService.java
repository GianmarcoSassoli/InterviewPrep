package com.league.service;

import com.league.dto.TeamPage;
import com.league.dto.TeamView;
import com.league.error.NotFoundException;
import com.league.model.Match;
import com.league.model.Team;
import com.league.repository.MatchRepository;
import com.league.repository.TeamRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TeamService {

    private final TeamRepository teams;
    private final MatchRepository matches;
    private final UnbeatenRun unbeatenRun;

    TeamService(TeamRepository teams, MatchRepository matches, UnbeatenRun unbeatenRun) {
        this.teams = teams;
        this.matches = matches;
        this.unbeatenRun = unbeatenRun;
    }

    public List<TeamView> all() {
        return teams.findAllByOrderByNameAsc().stream()
                .map(team -> new TeamView(team.getId(), team.getName()))
                .toList();
    }

    public Team find(long teamId) {
        return teams.findById(teamId).orElseThrow(() -> new NotFoundException("Team", teamId));
    }

    public TeamPage page(long teamId) {
        Team team = find(teamId);
        List<Match> played = matches.findByHomeGoalsNotNullOrderByDayAscIdAsc().stream()
                .filter(match -> match.involves(teamId))
                .toList();
        int goals = played.stream().mapToInt(match -> match.goalsOf(teamId)).sum();
        return new TeamPage(
                teamId,
                team.getName(),
                played.size(),
                average(goals, played.size()),
                unbeatenRun.longest(teamId, played));
    }

    /** With two decimals. A team that has not played yet has an average of zero. */
    private BigDecimal average(int goals, int played) {
        if (played == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(goals).divide(BigDecimal.valueOf(played), 2, RoundingMode.HALF_UP);
    }
}
