package com.trains.service;

import com.trains.dto.NewDelay;
import com.trains.model.Delay;
import com.trains.repository.DelayRepository;
import org.springframework.stereotype.Service;

@Service
public class DelayService {

    private final DelayRepository delays;
    private final Timetable timetable;

    DelayService(DelayRepository delays, Timetable timetable) {
        this.delays = delays;
        this.timetable = timetable;
    }

    public void report(NewDelay request) {
        if (request.minutes() < 0) {
            throw new IllegalArgumentException("A train is never early");
        }
        TrainRun run = timetable.run(timetable.find(request.trainId()), request.day());
        int stop = run.stopAt(request.station());
        if (stop < 0) {
            throw new IllegalArgumentException("This train does not stop there");
        }
        delays.save(new Delay(request.trainId(), request.day(), stop, request.minutes()));
    }
}
