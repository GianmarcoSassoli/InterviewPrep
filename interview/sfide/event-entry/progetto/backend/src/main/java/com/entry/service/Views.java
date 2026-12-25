package com.entry.service;

import com.entry.dto.EntryView;
import com.entry.dto.SeatView;
import com.entry.dto.ShowView;
import com.entry.dto.TicketView;
import com.entry.model.Entry;
import com.entry.model.Seat;
import com.entry.model.Show;
import com.entry.model.Ticket;

/** From the entities to what the page shows. */
final class Views {

    private Views() {
    }

    static TicketView of(Ticket ticket) {
        return new TicketView(ticket.getCode(), ticket.getHolder());
    }

    static EntryView of(Entry entry) {
        return new EntryView(
                entry.getId(),
                entry.getTicketCode(),
                entry.getHolder(),
                entry.getEnteredAt(),
                entry.getLeftAt());
    }

    static SeatView of(Seat seat) {
        return new SeatView(seat.getRow(), seat.getNumber(), seat.getTakenBy());
    }

    static ShowView of(Show show) {
        return new ShowView(show.getId(), show.getArtist(), show.getStartsAt(), show.getEndsAt());
    }
}
