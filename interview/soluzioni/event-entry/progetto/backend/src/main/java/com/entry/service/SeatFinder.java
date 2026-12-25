package com.entry.service;

import com.entry.model.Seat;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Looks for seats next to one another. */
@Component
public class SeatFinder {

    /** The first seats where a group can sit together, or none. The free seats are by row and number. */
    public List<Seat> together(List<Seat> free, int people) {
        List<Seat> found = new ArrayList<>();
        for (Seat seat : free) {
            if (!found.isEmpty() && !nextTo(found.getLast(), seat)) {
                found.clear();
            }
            found.add(seat);
            if (found.size() == people) {
                return found;
            }
        }
        return List.of();
    }

    private boolean nextTo(Seat left, Seat right) {
        return left.getRow().equals(right.getRow()) && left.getNumber() + 1 == right.getNumber();
    }
}
