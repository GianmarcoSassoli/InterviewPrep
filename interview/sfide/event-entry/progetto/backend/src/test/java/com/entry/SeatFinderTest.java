package com.entry;

import static org.assertj.core.api.Assertions.assertThat;

import com.entry.model.Seat;
import com.entry.service.SeatFinder;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class SeatFinderTest {

    private final SeatFinder finder = new SeatFinder();

    @Test
    void aGroupTakesTheFirstSeats() {
        assertThat(find(2, "A1", "A2", "A3")).containsExactly("A1", "A2");
    }

    @Test
    void aGroupIsNotDividedByATakenSeat() {
        assertThat(find(3, "A1", "A2", "A4", "A5", "A6")).containsExactly("A4", "A5", "A6");
    }

    @Test
    void aGroupSitsInOneRow() {
        assertThat(find(3, "A1", "A2", "B3", "B4", "B5")).containsExactly("B3", "B4", "B5");
    }

    @Test
    void sometimesThereAreNotEnoughSeats() {
        assertThat(find(4, "A1", "A2", "A3")).isEmpty();
    }

    /** The free seats are written as 'A1': the row and the number. */
    private List<String> find(int people, String... free) {
        List<Seat> seats = Stream.of(free)
                .map(name -> new Seat(name.substring(0, 1), Integer.parseInt(name.substring(1)), null))
                .toList();
        return finder.together(seats, people).stream().map(seat -> seat.getRow() + seat.getNumber()).toList();
    }
}
