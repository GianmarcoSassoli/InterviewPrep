package com.entry.service;

import com.entry.dto.DayView;
import com.entry.model.Entry;
import com.entry.repository.EntryRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DayService {

    private final TicketService tickets;
    private final EntryRepository entries;
    private final RushHour rushHour;

    DayService(TicketService tickets, EntryRepository entries, RushHour rushHour) {
        this.tickets = tickets;
        this.entries = entries;
        this.rushHour = rushHour;
    }

    public DayView day(LocalDate day) {
        List<Entry> arrived = entries.findByFestivalDayOrderByEnteredAtAscIdAsc(day);
        return new DayView(
                day,
                tickets.of(day).stream().map(Views::of).toList(),
                arrived.stream().map(Views::of).toList(),
                rushHour.find(arrived.stream().map(Entry::getEnteredAt).toList()).orElse(null));
    }
}
