package com.league;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.league.error.ConflictException;
import org.junit.jupiter.api.Test;

class MatchServiceTest extends LeagueTest {

    @Test
    void aTeamDoesNotPlayAgainstItself() {
        assertThatThrownBy(() -> plan(lions, lions, SUNDAY)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aTeamPlaysOneMatchAtHomeInADay() {
        plan(lions, tigers, SUNDAY);

        assertThatThrownBy(() -> plan(lions, panthers, SUNDAY)).isInstanceOf(ConflictException.class);
    }

    @Test
    void aTeamDoesNotPlayAtHomeAndAwayInTheSameDay() {
        plan(lions, tigers, SUNDAY);

        assertThatThrownBy(() -> plan(panthers, lions, SUNDAY)).isInstanceOf(ConflictException.class);
    }

    @Test
    void aTeamCanPlayAgainOnAnotherDay() {
        plan(lions, tigers, SUNDAY);

        assertThat(plan(panthers, lions, SUNDAY.plusWeeks(1)).home()).isEqualTo("Panthers");
    }
}
