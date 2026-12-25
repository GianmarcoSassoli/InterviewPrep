package com.entry.service;

import com.entry.dto.EntryView;
import com.entry.dto.HallView;
import com.entry.dto.NewEntry;
import com.entry.error.ConflictException;
import com.entry.error.NotFoundException;
import com.entry.model.Entry;
import com.entry.model.Ticket;
import com.entry.repository.EntryRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EntryService {

    private final EntryRepository entries;
    private final TicketService tickets;
    private final Hall hall;

    EntryService(EntryRepository entries, TicketService tickets, Hall hall) {
        this.entries = entries;
        this.tickets = tickets;
        this.hall = hall;
    }

    @Transactional
    public EntryView enter(NewEntry request) {
        LocalDateTime at = request.at() == null ? LocalDateTime.now() : request.at();
        Ticket ticket = tickets.find(request.code());
        LocalDate today = FestivalDay.of(at);
        if (!ticket.getValidOn().equals(today)) {
            throw new ConflictException("This ticket is for " + ticket.getValidOn());
        }
        if (entries.existsByTicketCode(ticket.getCode())) {
            throw new ConflictException("Somebody is already in with this ticket");
        }
        Entry entry = entries.save(new Entry(ticket.getCode(), ticket.getHolder(), today, at));
        if (!hall.takePlace()) {
            throw new ConflictException("The hall is full");
        }
        return Views.of(entry);
    }

    /** The person goes away and leaves a free place. */
    @Transactional
    public void leave(long entryId, LocalDateTime at) {
        Entry entry = entries.findById(entryId).orElseThrow(() -> new NotFoundException("Entry", entryId));
        if (entry.getLeftAt() != null) {
            throw new ConflictException(entry.getHolder() + " has already left");
        }
        entry.setLeftAt(at);
        hall.freePlace();
    }

    public HallView hall() {
        return new HallView(hall.inside(), hall.places());
    }
}
