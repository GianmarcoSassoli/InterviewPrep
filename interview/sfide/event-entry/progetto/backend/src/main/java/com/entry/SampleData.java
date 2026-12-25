package com.entry;

import com.entry.dto.EntryView;
import com.entry.dto.NewEntry;
import com.entry.model.Seat;
import com.entry.model.Show;
import com.entry.model.Ticket;
import com.entry.repository.SeatRepository;
import com.entry.repository.ShowRepository;
import com.entry.repository.TicketRepository;
import com.entry.service.EntryService;
import com.entry.service.FestivalDay;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts: yesterday, today and tomorrow. */
@Component
@ConditionalOnProperty("entry.sample-data")
class SampleData implements CommandLineRunner {

    private final TicketRepository tickets;
    private final SeatRepository seats;
    private final ShowRepository shows;
    private final EntryService entries;

    SampleData(
            TicketRepository tickets, SeatRepository seats, ShowRepository shows, EntryService entries) {
        this.tickets = tickets;
        this.seats = seats;
        this.shows = shows;
        this.entries = entries;
    }

    @Override
    public void run(String... args) {
        LocalDate today = FestivalDay.of(LocalDateTime.now());
        LocalDate yesterday = today.minusDays(1);
        LocalDate tomorrow = today.plusDays(1);

        came("JZ-A7K2", "Ada", yesterday, "20:40");
        came("JZ-B3M9", "Bruno", yesterday, "20:52");
        came("JZ-C5P1", "Carla", yesterday, "21:08");
        came("JZ-D8R4", "Dario", yesterday, "21:11");
        came("JZ-E2T6", "Elena", yesterday, "21:13");
        came("JZ-F9W3", "Franz", yesterday, "21:16");
        came("JZ-G4X8", "Giulia", yesterday, "21:19");
        came("JZ-H6Z5", "Hugo", yesterday, "21:21");
        came("JZ-I1B7", "Irene", yesterday, "21:47");
        ticket("JZ-J8C2", "Jonas", yesterday);

        ticket("JZ-K3D6", "Karim", today);
        ticket("JZ-L7F1", "Lucia", today);
        ticket("JZ-M5G9", "Marta", today);
        ticket("JZ-N2H4", "Nadia", today);
        ticket("JZ-O9K8", "Oscar", today);
        ticket("JZ-P6L3", "Paula", today);

        ticket("JZ-R1M5", "Rita", tomorrow);
        ticket("JZ-S4N7", "Simon", tomorrow);

        for (LocalDate day : List.of(yesterday, today, tomorrow)) {
            show("School band", day.atTime(20, 0), 45);
            show("Miriam Trio", day.atTime(21, 0), 60);
            show("The Late Trains", day.atTime(22, 15), 60);
            show("Olga Brandt", day.atTime(23, 30), 60);
            show("Jam session", day.plusDays(1).atTime(0, 45), 75);
        }

        row("A", "", "", "Family Conti", "Family Conti", "Family Conti", "Family Conti");
        row("B", "Radio Nord", "Radio Nord", "", "", "", "");
        row("C", "", "", "", "", "", "");
    }

    /** Somebody who came in at the given time and left at midnight. */
    private void came(String code, String holder, LocalDate day, String at) {
        ticket(code, holder, day);
        EntryView entry = entries.enter(new NewEntry(code, day.atTime(LocalTime.parse(at))));
        entries.leave(entry.id(), day.plusDays(1).atStartOfDay());
    }

    private void ticket(String code, String holder, LocalDate day) {
        tickets.save(new Ticket(code, holder, day));
    }

    private void show(String artist, LocalDateTime startsAt, int minutes) {
        shows.save(new Show(artist, startsAt, startsAt.plusMinutes(minutes)));
    }

    /** A row of seats: for each one the group that has it, or nothing if it is free. */
    private void row(String row, String... groups) {
        for (int i = 0; i < groups.length; i++) {
            seats.save(new Seat(row, i + 1, groups[i].isEmpty() ? null : groups[i]));
        }
    }
}
