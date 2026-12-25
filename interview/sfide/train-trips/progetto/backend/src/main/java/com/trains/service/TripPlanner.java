package com.trains.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;
import org.springframework.stereotype.Component;

/** Finds the trip that arrives first, also with changes. At the same time, fewer changes are better. */
@Component
public class TripPlanner {

    /** How long it takes to go from a train to another one. */
    private static final Duration CHANGE = Duration.ofMinutes(5);

    /** Who arrives first and, at the same time, with fewer trains. */
    private static final Comparator<Arrival> ORDER =
            Comparator.comparing(Arrival::at).thenComparing(arrival -> arrival.legs().size());

    /** The trains to take, or an empty list if there is no way. */
    public List<Leg> plan(List<TrainRun> runs, String from, String to, LocalDateTime start) {
        PriorityQueue<Arrival> next = new PriorityQueue<>(ORDER);
        Set<String> done = new HashSet<>();
        next.add(new Arrival(from, start, List.of()));
        while (!next.isEmpty()) {
            Arrival current = next.poll();
            if (current.station().equals(to)) {
                return current.legs();
            }
            for (TrainRun run : runs) {
                int stop = run.stopAt(current.station());
                if (stop >= 0 && !run.departure(stop).isBefore(current.ready())) {
                    for (int exit = stop + 1; exit < run.stops(); exit++) {
                        if (done.add(run.station(exit))) {
                            next.add(current.with(new Leg(run, stop, exit)));
                        }
                    }
                }
            }
        }
        return List.of();
    }

    /** Being in a station at some time, and the trains taken to get there. */
    private record Arrival(String station, LocalDateTime at, List<Leg> legs) {

        /** When it is possible to get on the next train. */
        LocalDateTime ready() {
            return legs.isEmpty() ? at : at.plus(CHANGE);
        }

        Arrival with(Leg leg) {
            List<Leg> longer = new ArrayList<>(legs);
            longer.add(leg);
            return new Arrival(leg.run().station(leg.to()), leg.run().plannedArrival(leg.to()), longer);
        }
    }
}
