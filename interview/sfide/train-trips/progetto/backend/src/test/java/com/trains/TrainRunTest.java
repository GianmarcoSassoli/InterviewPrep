package com.trains;

import static org.assertj.core.api.Assertions.assertThat;

import com.trains.model.Stop;
import com.trains.model.Train;
import com.trains.service.TrainRun;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TrainRunTest {

    private static final LocalDate MONDAY = LocalDate.of(2027, 3, 15);

    private final Train nightStar = new Train("Night Star", 4, Set.of(DayOfWeek.MONDAY), List.of(
            Stop.of("Southgate", "22:30", "22:30"),
            Stop.of("Oakfield", "23:40", "23:45"),
            Stop.of("Northport", "30:50", "30:50")));

    @Test
    void theTrainFollowsTheTimetable() {
        TrainRun run = new TrainRun(nightStar, MONDAY, Map.of());

        assertThat(run.departure(0)).isEqualTo(MONDAY.atTime(22, 30));
        assertThat(run.arrival(1)).isEqualTo(MONDAY.atTime(23, 40));
    }

    @Test
    void afterMidnightItIsTheNextDay() {
        TrainRun run = new TrainRun(nightStar, MONDAY, Map.of());

        assertThat(run.arrival(2)).isEqualTo(MONDAY.plusDays(1).atTime(6, 50));
    }

    @Test
    void aDelayGoesOnUntilTheLastStop() {
        TrainRun run = new TrainRun(nightStar, MONDAY, Map.of(0, 20));

        assertThat(run.departure(0)).isEqualTo(MONDAY.atTime(22, 50));
        assertThat(run.arrival(1)).isEqualTo(MONDAY.plusDays(1).atStartOfDay());
        assertThat(run.arrival(2)).isEqualTo(MONDAY.plusDays(1).atTime(7, 10));
    }

    @Test
    void aTrainCanGainTime() {
        TrainRun run = new TrainRun(nightStar, MONDAY, Map.of(0, 10, 1, 0));

        assertThat(run.departure(0)).isEqualTo(MONDAY.atTime(22, 40));
        assertThat(run.departure(1)).isEqualTo(MONDAY.atTime(23, 45));
    }
}
