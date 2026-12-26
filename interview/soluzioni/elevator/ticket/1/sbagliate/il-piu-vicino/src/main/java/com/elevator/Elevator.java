package com.elevator;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

/** An elevator that starts from floor 0 and moves one floor at a time. */
public class Elevator {

    public enum Direction {
        UP(1), DOWN(-1);

        private final int step;

        Direction(int step) {
            this.step = step;
        }

        private Direction opposite() {
            return this == UP ? DOWN : UP;
        }
    }

    private final int lastFloor;
    private final Set<Integer> buttons = new TreeSet<>();
    private final Set<Integer> callsUp = new TreeSet<>();
    private final Set<Integer> callsDown = new TreeSet<>();
    private final List<Integer> stops = new ArrayList<>();
    private int floor = 0;
    private Direction direction = Direction.UP;

    public Elevator(int lastFloor) {
        this.lastFloor = lastFloor;
    }

    /** Somebody inside presses a button. */
    public void press(int target) {
        check(target);
        buttons.add(target);
    }

    /** Somebody at a floor wants to go up or down. */
    public void call(int from, Direction wanted) {
        check(from);
        calls(wanted).add(from);
    }

    /** Opens the doors, or moves by one floor. Does nothing if nobody needs it. */
    public void step() {
        if (!isNeeded()) {
            return;
        }
        if (!stopsHere()) {
            int target = closest();
            if (target == floor) {
                direction = direction.opposite();
            } else {
                direction = target > floor ? Direction.UP : Direction.DOWN;
            }
        }
        if (stopsHere()) {
            openDoors();
        } else {
            floor += direction.step;
        }
    }

    public int floor() {
        return floor;
    }

    /** Whether somebody is still waiting for something. */
    public boolean isNeeded() {
        return requests().findAny().isPresent();
    }

    /** The floors where the doors have opened, from the first to the last. */
    public List<Integer> stops() {
        return List.copyOf(stops);
    }

    private boolean stopsHere() {
        return buttons.contains(floor) || calls(direction).contains(floor);
    }

    private int closest() {
        return requests().min(Comparator.comparing(target -> Math.abs(target - floor))).orElseThrow();
    }

    private void openDoors() {
        stops.add(floor);
        buttons.remove(floor);
        calls(direction).remove(floor);
    }

    private Set<Integer> calls(Direction wanted) {
        return wanted == Direction.UP ? callsUp : callsDown;
    }

    /** All the floors where somebody waits or wants to go. */
    private Stream<Integer> requests() {
        return Stream.of(buttons, callsUp, callsDown).flatMap(Set::stream);
    }

    private void check(int target) {
        if (target < 0 || target > lastFloor) {
            throw new IllegalArgumentException("There is no floor " + target);
        }
    }
}
