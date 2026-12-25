package com.trains.service;

import com.trains.dto.DirectTrain;
import com.trains.dto.LegView;
import com.trains.dto.TrainView;
import com.trains.dto.TripView;
import com.trains.model.Stop;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TripService {

    private final Timetable timetable;
    private final TripPlanner planner;
    private final SeatCounter seats;

    TripService(Timetable timetable, TripPlanner planner, SeatCounter seats) {
        this.timetable = timetable;
        this.planner = planner;
        this.seats = seats;
    }

    public List<TrainView> trains() {
        return timetable.trains().stream()
                .map(train -> new TrainView(
                        train.getId(), train.getName(), train.getStops().stream().map(Stop::station).toList()))
                .toList();
    }

    /** The trip that arrives first, for somebody who is in the station at the given time. */
    public TripView search(String from, String to, LocalDateTime at) {
        if (from.equals(to)) {
            throw new IllegalArgumentException("You are already there");
        }
        List<Leg> legs = planner.plan(timetable.around(at.toLocalDate()), from, to, at);
        return new TripView(legs.stream().map(this::view).toList());
    }

    /** The trains without changes that leave on a day, in order of time. */
    public List<DirectTrain> direct(String from, String to, LocalDate day) {
        List<DirectTrain> found = new ArrayList<>();
        for (TrainRun run : timetable.around(day)) {
            int start = run.stopAt(from);
            int end = run.stopAt(to);
            if (start >= 0 && end > start && run.departure(start).toLocalDate().equals(day)) {
                found.add(new DirectTrain(
                        run.train().getId(),
                        run.train().getName(),
                        run.day(),
                        run.departure(start),
                        run.arrival(end),
                        seats.free(run, start, end)));
            }
        }
        found.sort(Comparator.comparing(DirectTrain::departure));
        return found;
    }

    private LegView view(Leg leg) {
        TrainRun run = leg.run();
        return new LegView(
                run.train().getName(),
                run.station(leg.from()),
                run.station(leg.to()),
                run.departure(leg.from()),
                run.arrival(leg.to()));
    }
}
