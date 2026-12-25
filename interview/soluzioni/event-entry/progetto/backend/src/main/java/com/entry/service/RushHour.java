package com.entry.service;

import com.entry.model.Rush;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Finds the quarter of an hour in which the most people came in. */
@Component
public class RushHour {

    private static final Duration LENGTH = Duration.ofMinutes(15);

    /** The arrivals must be in order of time. With the same number of people, the first quarter wins. */
    public Optional<Rush> find(List<LocalDateTime> arrivals) {
        Rush busiest = null;
        int first = 0;
        for (int last = 0; last < arrivals.size(); last++) {
            while (!arrivals.get(last).isBefore(arrivals.get(first).plus(LENGTH))) {
                first++;
            }
            int people = last - first + 1;
            if (busiest == null || people > busiest.people()) {
                busiest = new Rush(arrivals.get(first), people);
            }
        }
        return Optional.ofNullable(busiest);
    }
}
