package com.league.service;

import com.league.model.Match;
import java.util.List;
import org.springframework.stereotype.Component;

/** Finds the most matches in a row that a team did not lose. */
@Component
public class UnbeatenRun {

    /** The matches must be of the team and in order of day. */
    public int longest(Long teamId, List<Match> played) {
        int longest = 0;
        int current = 0;
        for (Match match : played) {
            if (match.goalsOf(teamId) < match.goalsAgainst(teamId)) {
                current = 0;
            } else {
                current++;
                longest = Math.max(longest, current);
            }
        }
        return longest;
    }
}
