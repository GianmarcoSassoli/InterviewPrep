package com.league;

import static org.assertj.core.api.Assertions.assertThat;

import com.league.dto.MatchView;
import com.league.dto.NewResult;
import com.league.dto.Standing;
import org.junit.jupiter.api.Test;

class StandingsTest extends LeagueTest {

    @Test
    void beforeTheFirstMatchTheTableIsInOrderOfName() {
        assertThat(standings.table()).extracting(Standing::team).containsExactly("Lions", "Panthers", "Tigers");
    }

    @Test
    void aWinAtHomeIsWorthThreePoints() {
        played(panthers, tigers, SUNDAY, 2, 0);

        assertThat(standings.table().getFirst())
                .isEqualTo(new Standing(1, "Panthers", 1, 1, 0, 0, 2, 0, 3));
    }

    @Test
    void aWinAwayIsWorthThreePointsToo() {
        played(tigers, panthers, SUNDAY, 1, 3);

        assertThat(standings.table().getFirst())
                .isEqualTo(new Standing(1, "Panthers", 1, 1, 0, 0, 3, 1, 3));
    }

    @Test
    void aDrawIsWorthOnePoint() {
        played(tigers, panthers, SUNDAY, 1, 1);

        assertThat(standings.table()).extracting(Standing::points).containsExactly(1, 1, 0);
    }

    @Test
    void withTheSamePointsTheGoalDifferenceCounts() {
        played(lions, tigers, SUNDAY, 1, 0);
        played(panthers, tigers, SUNDAY.plusWeeks(1), 4, 1);

        assertThat(standings.table()).extracting(Standing::team).containsExactly("Panthers", "Lions", "Tigers");
    }

    @Test
    void theTableFollowsEveryNewResult() {
        played(panthers, tigers, SUNDAY, 0, 1);
        assertThat(standings.table().getFirst().team()).isEqualTo("Tigers");

        played(lions, tigers, SUNDAY.plusWeeks(1), 5, 0);

        assertThat(standings.table().getFirst().team()).isEqualTo("Lions");
    }

    @Test
    void theTableFollowsACorrectedResult() {
        MatchView match = played(panthers, tigers, SUNDAY, 0, 1);
        assertThat(standings.table().getFirst().team()).isEqualTo("Tigers");

        matches.setResult(match.id(), new NewResult(2, 1));

        assertThat(standings.table().getFirst().team()).isEqualTo("Panthers");
    }
}
