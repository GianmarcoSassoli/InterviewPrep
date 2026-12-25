package com.league;

import static org.assertj.core.api.Assertions.assertThat;

import com.league.service.TeamService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class TeamServiceTest extends LeagueTest {

    @Autowired TeamService teams;

    @Test
    void aTeamThatHasNotPlayedHasNoGoals() {
        assertThat(teams.page(lions.getId()).goalsPerMatch()).isZero();
    }

    @Test
    void theAverageHasTwoDecimals() {
        played(lions, tigers, SUNDAY, 2, 0);
        played(panthers, lions, SUNDAY.plusWeeks(1), 0, 1);
        played(tigers, lions, SUNDAY.plusWeeks(2), 1, 1);

        assertThat(teams.page(lions.getId()).goalsPerMatch()).isEqualByComparingTo("1.33");
    }

    @Test
    void theLongestRunEndsWithADefeat() {
        played(lions, tigers, SUNDAY, 2, 0);
        played(panthers, lions, SUNDAY.plusWeeks(1), 0, 0);
        played(tigers, lions, SUNDAY.plusWeeks(2), 3, 1);

        assertThat(teams.page(lions.getId()).longestUnbeatenRun()).isEqualTo(2);
    }

    @Test
    void theLongestRunCanBeTheOneOfToday() {
        played(lions, tigers, SUNDAY, 0, 2);
        played(panthers, lions, SUNDAY.plusWeeks(1), 0, 2);
        played(tigers, lions, SUNDAY.plusWeeks(2), 1, 1);

        assertThat(teams.page(lions.getId()).longestUnbeatenRun()).isEqualTo(2);
    }
}
