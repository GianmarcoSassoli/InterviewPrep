package com.entry;

import static org.assertj.core.api.Assertions.assertThat;

import com.entry.model.Show;
import com.entry.service.StageClock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class StageClockTest {

    private static final LocalDate FRIDAY = LocalDate.of(2027, 7, 2);

    private final StageClock clock = new StageClock();

    private final List<Show> shows = List.of(show(18), show(19), show(20), show(21), show(22), show(23));

    @Test
    void everyShowIsOnStageWhenItIsItsTurn() {
        assertThat(shows).allSatisfy(show ->
                assertThat(clock.onStage(shows, show.getStartsAt().plusMinutes(10))).contains(show));
    }

    @Test
    void betweenTwoShowsNobodyIsOnStage() {
        assertThat(clock.onStage(shows, FRIDAY.atTime(20, 50))).isEmpty();
    }

    @Test
    void beforeTheFirstShowNobodyIsOnStage() {
        assertThat(clock.onStage(shows, FRIDAY.atTime(17, 0))).isEmpty();
    }

    /** A show of 45 minutes. */
    private static Show show(int hour) {
        LocalDateTime start = FRIDAY.atTime(hour, 0);
        return new Show("Artist of " + hour, start, start.plusMinutes(45));
    }
}
