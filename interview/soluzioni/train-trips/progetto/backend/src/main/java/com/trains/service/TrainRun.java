package com.trains.service;

import com.trains.model.Stop;
import com.trains.model.Train;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/** A train on a given day, with its delays. */
public class TrainRun {

    private final Train train;
    private final LocalDate day;
    private final Map<Integer, Integer> delays;

    /** The delays are the minutes for each stop where somebody wrote one. */
    public TrainRun(Train train, LocalDate day, Map<Integer, Integer> delays) {
        this.train = train;
        this.day = day;
        this.delays = delays;
    }

    public Train train() {
        return train;
    }

    public LocalDate day() {
        return day;
    }

    public int stops() {
        return train.getStops().size();
    }

    public String station(int stop) {
        return train.getStops().get(stop).station();
    }

    /** The place of a station on the way of the train, or -1 if the train does not stop there. */
    public int stopAt(String station) {
        return train.getStops().stream().map(Stop::station).toList().indexOf(station);
    }

    /** When the train really arrives. */
    public LocalDateTime arrival(int stop) {
        return time(train.getStops().get(stop).arrival() + delay(stop));
    }

    /** When the train really leaves. */
    public LocalDateTime departure(int stop) {
        return time(train.getStops().get(stop).departure() + delay(stop));
    }

    /** When the train arrives according to the timetable, without delays. */
    public LocalDateTime plannedArrival(int stop) {
        return time(train.getStops().get(stop).arrival());
    }

    private int delay(int stop) {
        int delay = 0;
        for (int i = 0; i <= stop; i++) {
            delay = delays.getOrDefault(i, delay);
        }
        return delay;
    }

    private LocalDateTime time(int minutes) {
        return day.atStartOfDay().plusMinutes(minutes);
    }
}
