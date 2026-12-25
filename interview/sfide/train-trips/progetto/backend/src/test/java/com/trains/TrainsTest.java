package com.trains;

import com.trains.dto.NewTicket;
import com.trains.dto.TicketView;
import com.trains.model.Stop;
import com.trains.model.Train;
import com.trains.repository.DelayRepository;
import com.trains.repository.TicketRepository;
import com.trains.repository.TrainRepository;
import com.trains.service.TicketService;
import com.trains.service.TripService;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with one train of two seats. It starts every Monday and goes on in the night. */
@SpringBootTest(properties = "trains.sample-data=false")
abstract class TrainsTest {

    static final LocalDate MONDAY = LocalDate.of(2027, 3, 15);

    @Autowired TrainRepository trainRepository;
    @Autowired TicketRepository ticketRepository;
    @Autowired DelayRepository delayRepository;
    @Autowired TripService trips;
    @Autowired TicketService tickets;

    Train nightStar;

    @BeforeEach
    void emptyStations() {
        ticketRepository.deleteAll();
        delayRepository.deleteAll();
        trainRepository.deleteAll();
        nightStar = train("Night Star",
                Stop.of("Eastham", "20:00", "20:00"),
                Stop.of("Southgate", "21:25", "21:30"),
                Stop.of("Oakfield", "24:40", "24:45"),
                Stop.of("Northport", "30:50", "30:50"));
    }

    Train train(String name, Stop... stops) {
        return trainRepository.save(new Train(name, 2, Set.of(DayOfWeek.MONDAY), List.of(stops)));
    }

    TicketView buy(String from, String to) {
        return tickets.buy(new NewTicket(nightStar.getId(), MONDAY, from, to, "Lia"));
    }

    int freeSeats(String from, String to) {
        return trips.direct(from, to, MONDAY).getFirst().freeSeats();
    }
}
