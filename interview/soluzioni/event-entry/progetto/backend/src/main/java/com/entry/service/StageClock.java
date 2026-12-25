package com.entry.service;

import com.entry.model.Show;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Tells who is on stage at a given moment. */
@Component
public class StageClock {

    /** Looks for the show halving the programme at every step. The shows must be in order of time. */
    public Optional<Show> onStage(List<Show> shows, LocalDateTime at) {
        int low = 0;
        int high = shows.size() - 1;
        while (low <= high) {
            int middle = (low + high) / 2;
            Show show = shows.get(middle);
            if (at.isBefore(show.getStartsAt())) {
                high = middle - 1;
            } else if (at.isBefore(show.getEndsAt())) {
                return Optional.of(show);
            } else {
                low = middle + 1;
            }
        }
        return Optional.empty();
    }
}
