package com.rooms;

import static org.assertj.core.api.Assertions.assertThat;

import com.rooms.model.Talk;
import com.rooms.service.TalkPlanner;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class TalkPlannerTest {

    private final TalkPlanner planner = new TalkPlanner();

    @Test
    void talksWithoutOverlapsAreAllInTheProgramme() {
        assertThat(choose(talk("B", "10:00", "11:00"), talk("A", "09:00", "10:00"))).containsExactly("A", "B");
    }

    @Test
    void twoTalksAreNeverAtTheSameTime() {
        assertThat(choose(talk("A", "09:00", "10:00"), talk("B", "09:30", "10:30"))).containsExactly("A");
    }

    @Test
    void theProgrammeHasAsManyTalksAsPossible() {
        List<String> programme = choose(
                talk("Long", "09:00", "12:00"),
                talk("A", "09:15", "10:00"),
                talk("B", "10:00", "10:45"),
                talk("C", "11:00", "12:30"));

        assertThat(programme).containsExactly("A", "B", "C");
    }

    private List<String> choose(Talk... talks) {
        return planner.choose(List.of(talks)).stream().map(Talk::getTitle).toList();
    }

    private Talk talk(String title, String from, String to) {
        return new Talk(title, "Leo", LocalTime.parse(from), LocalTime.parse(to));
    }
}
