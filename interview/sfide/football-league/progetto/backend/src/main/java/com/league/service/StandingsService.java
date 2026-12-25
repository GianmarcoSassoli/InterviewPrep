package com.league.service;

import com.league.dto.Standing;
import com.league.repository.MatchRepository;
import com.league.repository.TeamRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** Keeps the table ready, because everybody looks at it all the time. */
@Service
public class StandingsService {

    private final TeamRepository teams;
    private final MatchRepository matches;
    private final StandingsCalculator calculator;
    private volatile List<Standing> table;

    StandingsService(TeamRepository teams, MatchRepository matches, StandingsCalculator calculator) {
        this.teams = teams;
        this.matches = matches;
        this.calculator = calculator;
    }

    public List<Standing> table() {
        List<Standing> ready = table;
        if (ready == null) {
            ready = calculator.table(teams.findAll(), matches.findByHomeGoalsNotNullOrderByDayAscIdAsc());
            table = ready;
        }
        return ready;
    }

    /** The table will be made again the next time somebody looks at it. */
    public void refresh() {
        table = null;
    }
}
