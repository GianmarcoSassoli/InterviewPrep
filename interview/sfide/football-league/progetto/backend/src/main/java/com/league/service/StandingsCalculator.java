package com.league.service;

import com.league.dto.Standing;
import com.league.model.Match;
import com.league.model.Team;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.springframework.stereotype.Component;

/** Makes the table: points first, then goal difference, goals scored and name. */
@Component
public class StandingsCalculator {

    private static final Comparator<TeamRecord> ORDER = Comparator.comparingInt(TeamRecord::points)
            .thenComparingInt(TeamRecord::goalDifference)
            .thenComparingInt(TeamRecord::scored)
            .reversed()
            .thenComparing(TeamRecord::team);

    public List<Standing> table(List<Team> teams, List<Match> played) {
        Map<Long, TeamRecord> records = new HashMap<>();
        for (Team team : teams) {
            records.put(team.getId(), new TeamRecord(team.getName()));
        }
        for (Match match : played) {
            records.get(match.getHome().getId()).add(match.getHomeGoals(), match.getAwayGoals());
            records.get(match.getAway().getId()).add(match.getHomeGoals(), match.getAwayGoals());
        }
        List<TeamRecord> sorted = records.values().stream().sorted(ORDER).toList();
        return IntStream.range(0, sorted.size()).mapToObj(i -> sorted.get(i).at(i + 1)).toList();
    }
}
