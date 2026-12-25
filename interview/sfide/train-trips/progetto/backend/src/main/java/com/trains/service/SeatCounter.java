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
        int taken = 0;
        for (Ticket ticket : tickets.findByTrainIdAndDay(run.train().getId(), run.day())) {
            if (ticket.getFromStop() < to && ticket.getToStop() > from) {
                taken++;
            }
        }
        return run.train().getSeats() - taken;
    }
}
