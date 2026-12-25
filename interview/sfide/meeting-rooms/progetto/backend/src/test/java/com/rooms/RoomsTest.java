package com.rooms;

import com.rooms.dto.MeetingView;
import com.rooms.dto.NewMeeting;
import com.rooms.model.Room;
import com.rooms.repository.MeetingRepository;
import com.rooms.repository.RoomRepository;
import com.rooms.service.BookingService;
import com.rooms.service.WaitingList;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with one room, Birch, 8 seats, and an empty calendar. */
@SpringBootTest(properties = "rooms.sample-data=false")
abstract class RoomsTest {

    /** A Monday. In the night between 27 and 28 March the clocks go one hour forward. */
    static final LocalDate MONDAY = LocalDate.of(2027, 3, 15);

    @Autowired RoomRepository rooms;
    @Autowired MeetingRepository meetings;
    @Autowired WaitingList waitingList;
    @Autowired BookingService bookings;

    Room birch;

    @BeforeEach
    void emptyCalendar() {
        waitingList.clear();
        meetings.deleteAll();
        rooms.deleteAll();
        birch = rooms.save(new Room("Birch", 8));
    }

    MeetingView book(String title, LocalDate day, String from, String to) {
        return bookWeekly(title, day, from, to, 1).getFirst();
    }

    List<MeetingView> bookWeekly(String title, LocalDate day, String from, String to, int weeks) {
        return bookings.book(new NewMeeting(
                birch.getId(), title, "Teresa", 5, day, LocalTime.parse(from), LocalTime.parse(to), weeks));
    }
}
