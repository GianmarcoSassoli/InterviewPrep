package com.entry.service;

import com.entry.dto.ProgrammeView;
import com.entry.model.Show;
import com.entry.repository.ShowRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProgrammeService {

    private final ShowRepository shows;
    private final StageClock clock;

    ProgrammeService(ShowRepository shows, StageClock clock) {
        this.shows = shows;
        this.clock = clock;
    }

    /** The programme of the night in which a moment falls. */
    public ProgrammeView at(LocalDateTime moment) {
        LocalDate day = FestivalDay.of(moment);
        List<Show> night = shows.findByStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAsc(
                FestivalDay.startOf(day), FestivalDay.startOf(day.plusDays(1)));
        return new ProgrammeView(
                night.stream().map(Views::of).toList(),
                clock.onStage(night, moment).map(Views::of).orElse(null));
    }
}
