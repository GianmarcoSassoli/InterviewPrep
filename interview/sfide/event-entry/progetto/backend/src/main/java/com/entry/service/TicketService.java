package com.entry.service;

import com.entry.error.NotFoundException;
import com.entry.model.Ticket;
import com.entry.repository.TicketRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class TicketService {

    private final TicketRepository tickets;

    TicketService(TicketRepository tickets) {
        this.tickets = tickets;
    }

    /** Finds a ticket, however its code is typed. */
    public Ticket find(String code) {
        return tickets.findByCode(code.strip().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new NotFoundException("Ticket", code));
    }

    public List<Ticket> of(LocalDate day) {
        return tickets.findByValidOnOrderByHolderAscIdAsc(day);
    }

    /** Makes a ticket for a guest. */
    public Ticket create(String holder, LocalDate day) {
        String code = "GUEST-%03d".formatted(tickets.count() + 1);
        return tickets.save(new Ticket(code, holder, day));
    }
}
