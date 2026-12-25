package com.delivery.service;

import com.delivery.model.Position;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import org.springframework.stereotype.Component;

/** The streets of the town. From a crossing to the next one it takes one minute by bike. */
@Component
public class TownMap {

    /** A dot is a street, everything else is a building or the river. */
    private static final List<String> TOWN = List.of(
            "............",
            ".##.####.##.",
            ".##......##.",
            "....~~~~....",
            ".##.~~~~.##.",
            ".##......##.",
            "............");

    private final List<String> rows;

    public TownMap() {
        this(TOWN);
    }

    public TownMap(List<String> rows) {
        this.rows = rows;
    }

    public List<String> rows() {
        return rows;
    }

    /** The minutes of the shortest way, or nothing if there is no way. */
    public OptionalInt minutes(Position from, Position to) {
        Map<Position, Integer> minutes = new HashMap<>();
        Deque<Position> next = new ArrayDeque<>();
        if (isStreet(from)) {
            minutes.put(from, 0);
            next.addLast(from);
        }
        while (!next.isEmpty()) {
            Position current = next.pollFirst();
            if (current.equals(to)) {
                return OptionalInt.of(minutes.get(current));
            }
            for (Position near : around(current)) {
                if (isStreet(near) && !minutes.containsKey(near)) {
                    minutes.put(near, minutes.get(current) + 1);
                    next.addLast(near);
                }
            }
        }
        return OptionalInt.empty();
    }

    private List<Position> around(Position p) {
        return List.of(
                new Position(p.x() + 1, p.y()),
                new Position(p.x() - 1, p.y()),
                new Position(p.x(), p.y() + 1),
                new Position(p.x(), p.y() - 1));
    }

    private boolean isStreet(Position p) {
        return p.y() >= 0
                && p.y() < rows.size()
                && p.x() >= 0
                && p.x() < rows.get(p.y()).length()
                && rows.get(p.y()).charAt(p.x()) == '.';
    }
}
