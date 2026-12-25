package com.trains;

import static org.assertj.core.api.Assertions.assertThat;

import com.trains.model.Stop;
import com.trains.model.Train;
import com.trains.service.TrainRun;
import com.trains.service.TripPlanner;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TripPlannerTest {

    private static final LocalDate MONDAY = LocalDate.of(2027, 3, 15);

    private final TripPlanner planner = new TripPlanner();
    private final TrainRun coast = run("Coast Line", Map.of(),
            Stop.of("Northport", "8:00", "8:00"),
            Stop.of("Oakfield", "10:10", "10:15"),
            Stop.of("Southgate", "12:30", "12:30"));
    private final TrainRun hill = run("Hill Local", Map.of(),
            Stop.of("Hillside", "10:25", "10:25"), Stop.of("Southgate", "11:30", "11:30"));

    @Test
    void oneTrainCanBeEnough() {
        assertThat(plan(List.of(coast), "Northport", "Oakfield")).containsExactly("Coast Line");
    }

    @Test
    void theTripThatArrivesFirstWins() {
        TrainRun arrow = arrowUntil("10:20", Map.of());

        assertThat(plan(List.of(coast, arrow, hill), "Northport", "Southgate"))
                .containsExactly("Arrow", "Hill Local");
    }

    @Test
    void aChangeTakesFiveMinutes() {
        TrainRun arrow = arrowUntil("10:21", Map.of());

        assertThat(plan(List.of(coast, arrow, hill), "Northport", "Southgate")).containsExactly("Coast Line");
    }

    @Test
    void aLateTrainMissesTheNextOne() {
        TrainRun arrow = arrowUntil("10:20", Map.of(1, 15));

        assertThat(plan(List.of(arrow, hill), "Northport", "Southgate")).isEmpty();
    }

    @Test
    void aTrainThatHasLeftIsLost() {
        assertThat(planner.plan(List.of(coast), "Northport", "Oakfield", MONDAY.atTime(8, 1))).isEmpty();
    }

    @Test
    void trainsDoNotGoBackwards() {
        assertThat(plan(List.of(coast), "Southgate", "Northport")).isEmpty();
    }

    private List<String> plan(List<TrainRun> runs, String from, String to) {
        return planner.plan(runs, from, to, MONDAY.atTime(7, 30)).stream()
                .map(leg -> leg.run().train().getName())
                .toList();
    }

    private TrainRun arrowUntil(String arrival, Map<Integer, Integer> delays) {
        return run("Arrow", delays,
                Stop.of("Northport", "8:20", "8:20"), Stop.of("Hillside", arrival, arrival));
    }

    private static TrainRun run(String name, Map<Integer, Integer> delays, Stop... stops) {
        return new TrainRun(new Train(name, 4, Set.of(DayOfWeek.MONDAY), List.of(stops)), MONDAY, delays);
    }
}
