package com.elevator;

import static com.elevator.Elevator.Direction.DOWN;
import static com.elevator.Elevator.Direction.UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class ElevatorTest {

    private final Elevator elevator = new Elevator(8);

    /** Lets the elevator work until nobody needs it. */
    private void run() {
        for (int i = 0; i < 100 && elevator.isNeeded(); i++) {
            elevator.step();
        }
        assertFalse(elevator.isNeeded());
    }

    @Test
    void itMovesOneFloorAtATime() {
        elevator.press(2);
        elevator.step();
        assertEquals(1, elevator.floor());

        elevator.step();
        elevator.step();
        assertEquals(2, elevator.floor());
        assertEquals(List.of(2), elevator.stops());
    }

    @Test
    void itGoesWhereItIsCalled() {
        elevator.call(5, DOWN);
        run();
        assertEquals(List.of(5), elevator.stops());

        elevator.press(1);
        run();
        assertEquals(List.of(5, 1), elevator.stops());
    }

    @Test
    void itStopsAtTheFloorsOnTheWay() {
        elevator.press(6);
        elevator.press(3);
        elevator.call(4, UP);
        run();

        assertEquals(List.of(3, 4, 6), elevator.stops());
    }

    @Test
    void itStandsStillWhenNobodyNeedsIt() {
        elevator.step();
        assertEquals(0, elevator.floor());
        assertEquals(List.of(), elevator.stops());
    }

    @Test
    void onlyRealFloorsCanBeChosen() {
        assertThrows(IllegalArgumentException.class, () -> elevator.press(9));
        assertThrows(IllegalArgumentException.class, () -> elevator.call(-1, UP));
    }
}
