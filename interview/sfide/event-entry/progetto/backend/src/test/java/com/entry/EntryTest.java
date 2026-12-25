package com.entry;

import com.entry.dto.EntryView;
import com.entry.dto.NewEntry;
import com.entry.model.Ticket;
import com.entry.repository.EntryRepository;
import com.entry.repository.TicketRepository;
import com.entry.service.EntryService;
import com.entry.service.Hall;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with an empty hall of 2 places and no tickets. */
@SpringBootTest(properties = {"entry.sample-data=false", "entry.places=2"})
abstract class EntryTest {

    static final LocalDate FRIDAY = LocalDate.of(2027, 7, 2);

    @Autowired TicketRepository tickets;
    @Autowired EntryRepository entries;
    @Autowired EntryService service;
    @Autowired Hall hall;

    @BeforeEach
    void emptyHall() {
        entries.deleteAll();
        tickets.deleteAll();
        hall.empty();
    }

    void ticket(String code, String holder) {
        tickets.save(new Ticket(code, holder, FRIDAY));
    }

    EntryView enter(String code) {
        return service.enter(new NewEntry(code, FRIDAY.atTime(21, 0)));
    }
}
