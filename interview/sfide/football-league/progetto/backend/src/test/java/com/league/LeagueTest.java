package com.league;

import com.league.dto.MatchView;
import com.league.dto.NewMatch;
import com.league.dto.NewResult;
import com.league.model.Team;
import com.league.repository.MatchRepository;
import com.league.repository.TeamRepository;
import com.league.service.MatchService;
import com.league.service.StandingsService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with three teams and no matches. */
@SpringBootTest(properties = "league.sample-data=false")
abstract class LeagueTest {

    static final LocalDate SUNDAY = LocalDate.of(2027, 3, 14);

    @Autowired TeamRepository teamRepository;
    @Autowired MatchRepository matchRepository;
    @Autowired StandingsService standings;
    @Autowired MatchService matches;

    Team lions;
    Team panthers;
    Team tigers;

    @BeforeEach
    void newSeason() {
        matchRepository.deleteAll();
        teamRepository.deleteAll();
        lions = teamRepository.save(new Team("Lions"));
        panthers = teamRepository.save(new Team("Panthers"));
        tigers = teamRepository.save(new Team("Tigers"));
        standings.refresh();
    }

    MatchView plan(Team home, Team away, LocalDate day) {
        return matches.plan(new NewMatch(home.getId(), away.getId(), day));
    }

    MatchView played(Team home, Team away, LocalDate day, int homeGoals, int awayGoals) {
        return matches.setResult(plan(home, away, day).id(), new NewResult(homeGoals, awayGoals));
    }
}
