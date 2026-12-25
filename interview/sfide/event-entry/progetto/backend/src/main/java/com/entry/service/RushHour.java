package com.entry.service;

import com.entry.model.Rush;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.springframework.stereotype.Component;

/** Finds the quarter of an hour in which the most people came in. */
@Component
public class RushHour {

    private static final int LENGTH = 15;

    /** With the same number of people, the first quarter wins. */
    public Optional<Rush> find(List<LocalDateTime> arrivals) {
        Map<LocalDateTime, Integer> quarters = new TreeMap<>();
        for (LocalDateTime arrival : arrivals) {
            quarters.merge(quarterOf(arrival), 1, Integer::sum);
        }
        Rush busiest = null;
        for (Map.Entry<LocalDateTime, Integer> quarter : quarters.entrySet()) {
            if (busiest == null || quarter.getValue() > busiest.people()) {
                busiest = new Rush(quarter.getKey(), quarter.getValue());
            }
        }
        return Optional.ofNullable(busiest);
    }

    private LocalDateTime quarterOf(LocalDateTime arrival) {
        return arrival.truncatedTo(ChronoUnit.HOURS).plusMinutes(arrival.getMinute() / LENGTH * LENGTH);
    }
}
