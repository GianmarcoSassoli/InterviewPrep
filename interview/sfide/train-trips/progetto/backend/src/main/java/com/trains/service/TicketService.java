package com.trains.service;

import com.trains.dto.NewTicket;
import com.trains.dto.TicketView;
import com.trains.error.ConflictException;
import com.trains.model.Ticket;
import com.trains.repository.TicketRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TicketService {

    private final TicketRepository tickets;
    private final Timetable timetable;
    private final SeatCounter seats;

    TicketService(TicketRepository tickets, Timetable timetable, SeatCounter seats) {
        this.tickets = tickets;
        this.timetable = timetable;
        this.seats = seats;
    }

    public List<TicketView> all() {
        return tickets.findAllByOrderByIdDesc().stream().map(this::view).toList();
    }

    public TicketView buy(NewTicket request) {
        TrainRun run = timetable.run(timetable.find(request.trainId()), request.day());
        int from = run.stopAt(request.from());
        int to = run.stopAt(request.to());
        if (from < 0 || to <= from) {
            throw new IllegalArgumentException("This train does not go from there to there");
        }
        if (seats.free(run, from, to) == 0) {
            throw new ConflictException("There are no seats left");
        }
        return view(tickets.save(
                new Ticket(run.train(), run.day(), from, to, request.passenger().strip())));
    }

    public void giveBack(long ticketId) {
        tickets.deleteById(ticketId);
    }

    private TicketView view(Ticket ticket) {
        TrainRun run = timetable.run(ticket.getTrain(), ticket.getDay());
        return new TicketView(
                ticket.getId(),
                ticket.getPassenger(),
                ticket.getTrain().getName(),
                run.station(ticket.getFromStop()),
                run.station(ticket.getToStop()),
                run.departure(ticket.getFromStop()));
    }
}
