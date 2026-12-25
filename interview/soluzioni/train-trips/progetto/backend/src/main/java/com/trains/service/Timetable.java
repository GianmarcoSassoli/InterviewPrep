package com.trains.service;

import com.trains.error.NotFoundException;
import com.trains.model.Delay;
import com.trains.model.Train;
import com.trains.repository.DelayRepository;
import com.trains.repository.TrainRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/** Knows which trains are on the way. */
@Service
public class Timetable {

    private final TrainRepository trains;
    private final DelayRepository delays;

    Timetable(TrainRepository trains, DelayRepository delays) {
        this.trains = trains;
        this.delays = delays;
    }

    public List<Train> trains() {
        return trains.findAllByOrderByIdAsc();
    }

    public Train find(long trainId) {
        return trains.findById(trainId).orElseThrow(() -> new NotFoundException("Train", trainId));
    }

    /** Everything that somebody can take on a day: also what started the day before and is still going. */
    public List<TrainRun> around(LocalDate day) {
        List<TrainRun> runs = new ArrayList<>();
        for (LocalDate start : List.of(day.minusDays(1), day, day.plusDays(1))) {
            for (Train train : trains()) {
                if (train.getDays().contains(start.getDayOfWeek())) {
                    runs.add(run(train, start));
                }
            }
        }
        return runs;
    }

    public TrainRun run(Train train, LocalDate day) {
        Map<Integer, Integer> minutes = new HashMap<>();
        for (Delay delay : delays.findByTrainIdAndDayOrderByIdAsc(train.getId(), day)) {
            minutes.put(delay.getStop(), delay.getMinutes());
        }
        return new TrainRun(train, day, minutes);
    }
}
