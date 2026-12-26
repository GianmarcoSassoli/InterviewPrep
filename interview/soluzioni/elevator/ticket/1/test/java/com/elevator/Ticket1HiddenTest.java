package com.elevator;

import static com.elevator.Elevator.Direction.DOWN;
import static com.elevator.Elevator.Direction.UP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.Test;

class Ticket1HiddenTest {

    private final Elevator elevator = new Elevator(8);

    private void runUntilStop() {
        int before = elevator.stops().size();
        for (int i = 0; i < 40 && elevator.stops().size() == before; i++) {
            elevator.step();
        }
    }

    private void expectStops(Integer... floors) {
        for (int i = 0; i < 100 && elevator.isNeeded(); i++) {
            elevator.step();
        }
        assertFalse(elevator.isNeeded());
        assertEquals(List.of(floors), elevator.stops());
    }

    @Test
    void itFinishesOneWayBeforeTurning() {
        elevator.press(3);
        elevator.call(7, DOWN);
        runUntilStop();
        elevator.press(1);
        elevator.press(2);
        expectStops(3, 7, 2, 1);
    }

    @Test
    void whoIsFarIsNotForgottenWhileOthersAreClose() {
        elevator.press(2);
        runUntilStop();
        elevator.call(6, DOWN);
        elevator.press(1);
        elevator.step();
        elevator.press(1);
        elevator.press(3);
        expectStops(2, 3, 6, 1);
    }

    @Test
    void itPicksUpOnlyWhoGoesTheSameWay() {
        elevator.press(5);
        elevator.call(3, DOWN);
        elevator.call(4, UP);
        expectStops(4, 5, 3);
    }

    @Test
    void whoGoesTheOtherWayIsPickedUpOnTheWayBack() {
        elevator.press(3);
        elevator.call(3, DOWN);
        elevator.call(6, DOWN);
        expectStops(3, 6, 3);
    }

    @Test
    void theDoorsOpenOnceForEverybody() {
        elevator.press(3);
        elevator.call(3, UP);
        elevator.press(3);
        elevator.press(5);
        expectStops(3, 5);
    }
}
