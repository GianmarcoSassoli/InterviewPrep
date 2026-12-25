package com.rooms.service;

import com.rooms.model.Meeting;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RoomCounter {

    /** Somebody enters a room (1) or leaves it (-1). */
    private record Change(Instant moment, int rooms) {
    }

    /** How many rooms are taken at the same time, at the busiest moment. */
    public int neededFor(List<Meeting> meetings) {
        List<Change> changes = new ArrayList<>();
        for (Meeting meeting : meetings) {
            changes.add(new Change(meeting.getStartsAt(), 1));
            changes.add(new Change(meeting.getEndsAt(), -1));
        }
        changes.sort(Comparator.comparing(Change::moment).thenComparing(Change::rooms));

        int taken = 0;
        int most = 0;
        for (Change change : changes) {
            taken += change.rooms();
            most = Math.max(most, taken);
        }
        return most;
    }
}
