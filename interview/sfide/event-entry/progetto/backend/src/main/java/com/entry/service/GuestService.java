package com.entry.service;

import com.entry.dto.GuestsView;
import com.entry.dto.NewGuests;
import com.entry.model.GuestList;
import com.entry.model.GuestList.Guest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GuestService {

    private final GuestListReader reader;
    private final TicketService tickets;

    GuestService(GuestListReader reader, TicketService tickets) {
        this.reader = reader;
        this.tickets = tickets;
    }

    /** Makes a ticket for every person of the list. */
    @Transactional
    public GuestsView add(NewGuests request) {
        GuestList list = reader.read(request.list());
        int newTickets = 0;
        for (Guest guest : list.guests()) {
            for (int person = 0; person < guest.people(); person++) {
                tickets.create(guest.name(), request.day());
                newTickets++;
            }
        }
        return new GuestsView(newTickets, list.wrongLines());
    }
}
