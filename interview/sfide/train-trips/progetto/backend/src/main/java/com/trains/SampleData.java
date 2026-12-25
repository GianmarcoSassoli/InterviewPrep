package com.trains;

import com.trains.dto.NewTicket;
import com.trains.model.Stop;
import com.trains.model.Train;
import com.trains.repository.TrainRepository;
import com.trains.service.TicketService;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("trains.sample-data")
class SampleData implements CommandLineRunner {

    private static final Set<DayOfWeek> EVERY_DAY = Set.of(DayOfWeek.values());
    private static final Set<DayOfWeek> WEEKEND = Set.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);

    private final TrainRepository trains;
    private final TicketService tickets;

    SampleData(TrainRepository trains, TicketService tickets) {
        this.trains = trains;
        this.tickets = tickets;
    }

    @Override
    public void run(String... args) {
        train("Coast Line", 6, EVERY_DAY,
                Stop.of("Northport", "8:00", "8:00"),
                Stop.of("Riverton", "9:00", "9:05"),
                Stop.of("Oakfield", "10:10", "10:15"),
                Stop.of("Southgate", "12:30", "12:30"));
        Train arrow = train("Arrow", 4, EVERY_DAY,
                Stop.of("Northport", "8:20", "8:20"),
                Stop.of("Oakfield", "9:20", "9:25"),
                Stop.of("Hillside", "10:20", "10:20"));
        train("Hill Local", 5, EVERY_DAY,
                Stop.of("Hillside", "10:30", "10:30"),
                Stop.of("Southgate", "11:30", "11:30"),
                Stop.of("Eastham", "12:10", "12:10"));
        train("Beach Train", 8, WEEKEND,
                Stop.of("Oakfield", "9:30", "9:30"),
                Stop.of("Southgate", "11:00", "11:00"));
        train("Evening Coast", 6, EVERY_DAY,
                Stop.of("Southgate", "18:00", "18:00"),
                Stop.of("Oakfield", "20:10", "20:15"),
                Stop.of("Riverton", "21:20", "21:25"),
                Stop.of("Northport", "22:20", "22:20"));
        train("Night Star", 4, EVERY_DAY,
                Stop.of("Eastham", "21:40", "21:40"),
                Stop.of("Southgate", "22:25", "22:30"),
                Stop.of("Oakfield", "24:40", "24:45"),
                Stop.of("Northport", "30:50", "30:50"));

        LocalDate tomorrow = LocalDate.now().plusDays(1);
        ticket(arrow, tomorrow, "Northport", "Oakfield", "Marco");
        ticket(arrow, tomorrow, "Northport", "Oakfield", "Lia");
        ticket(arrow, tomorrow, "Oakfield", "Hillside", "Sergio");
        ticket(arrow, tomorrow, "Oakfield", "Hillside", "Nora");
    }

    private Train train(String name, int seats, Set<DayOfWeek> days, Stop... stops) {
        return trains.save(new Train(name, seats, days, List.of(stops)));
    }

    private void ticket(Train train, LocalDate day, String from, String to, String passenger) {
        tickets.buy(new NewTicket(train.getId(), day, from, to, passenger));
    }
}
