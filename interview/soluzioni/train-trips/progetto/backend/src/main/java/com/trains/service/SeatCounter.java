package com.trains.service;

import com.trains.model.Ticket;
import com.trains.repository.TicketRepository;
import org.springframework.stereotype.Component;

/** Counts the seats that are free for a whole trip. */
@Component
public class SeatCounter {

    private final TicketRepository tickets;

    SeatCounter(TicketRepository tickets) {
        this.tickets = tickets;
    }

    /** When somebody gets off, the same seat is free for somebody else. */
    public int free(TrainRun run, int from, int to) {
        int[] taken = new int[run.stops()];
        for (Ticket ticket : tickets.findByTrainIdAndDay(run.train().getId(), run.day())) {
            for (int stop = ticket.getFromStop(); stop < ticket.getToStop(); stop++) {
                taken[stop]++;
            }
        }
        int most = 0;
        for (int stop = from; stop < to; stop++) {
            most = Math.max(most, taken[stop]);
        }
        return run.train().getSeats() - most;
    }
}
