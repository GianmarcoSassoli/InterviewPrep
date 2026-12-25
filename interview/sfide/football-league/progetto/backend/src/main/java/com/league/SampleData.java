package com.league;

import com.league.model.Match;
import com.league.model.Team;
import com.league.repository.MatchRepository;
import com.league.repository.TeamRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("league.sample-data")
class SampleData implements CommandLineRunner {

    private final TeamRepository teams;
    private final MatchRepository matches;

    SampleData(TeamRepository teams, MatchRepository matches) {
        this.teams = teams;
        this.matches = matches;
    }

    @Override
    public void run(String... args) {
        LocalDate lastSunday = LocalDate.now().with(TemporalAdjusters.previous(DayOfWeek.SUNDAY));
        Team bears = teams.save(new Team("Bears"));
        Team eagles = teams.save(new Team("Eagles"));
        Team lions = teams.save(new Team("Lions"));
        Team panthers = teams.save(new Team("Panthers"));
        Team tigers = teams.save(new Team("Tigers"));
        Team wolves = teams.save(new Team("Wolves"));

        LocalDate first = lastSunday.minusWeeks(2);
        played(panthers, lions, first, 1, 2);
        played(tigers, bears, first, 0, 2);
        played(eagles, wolves, first, 1, 1);

        LocalDate second = lastSunday.minusWeeks(1);
        played(tigers, panthers, second, 1, 3);
        played(lions, eagles, second, 1, 1);
        played(wolves, bears, second, 2, 0);

        played(panthers, eagles, lastSunday, 2, 2);
        played(bears, lions, lastSunday, 0, 1);
        played(wolves, tigers, lastSunday, 1, 0);

        LocalDate next = lastSunday.plusWeeks(1);
        matches.save(new Match(wolves, panthers, next));
        matches.save(new Match(lions, tigers, next));
    }

    private void played(Team home, Team away, LocalDate day, int homeGoals, int awayGoals) {
        Match match = new Match(home, away, day);
        match.setResult(homeGoals, awayGoals);
        matches.save(match);
    }
}
