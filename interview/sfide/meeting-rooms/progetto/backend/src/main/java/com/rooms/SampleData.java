package com.rooms;

import com.rooms.dto.NewMeeting;
import com.rooms.dto.NewRequest;
import com.rooms.model.Priority;
import com.rooms.model.Room;
import com.rooms.model.Talk;
import com.rooms.repository.RoomRepository;
import com.rooms.repository.TalkRepository;
import com.rooms.service.BookingService;
import com.rooms.service.WaitingService;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("rooms.sample-data")
class SampleData implements CommandLineRunner {

    private final RoomRepository rooms;
    private final TalkRepository talks;
    private final BookingService bookings;
    private final WaitingService waiting;

    SampleData(
            RoomRepository rooms, TalkRepository talks, BookingService bookings, WaitingService waiting) {
        this.rooms = rooms;
        this.talks = talks;
        this.bookings = bookings;
        this.waiting = waiting;
    }

    @Override
    public void run(String... args) {
        Room cedar = rooms.save(new Room("Cedar", 4));
        Room birch = rooms.save(new Room("Birch", 8));
        Room oak = rooms.save(new Room("Oak", 20));

        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);
        LocalDate monday = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        meeting(birch, "Team meeting", "Teresa", 8, monday, "10:00", "11:00", 52);
        meeting(cedar, "Stand-up", "Marta", 4, today.minusDays(19), "09:00", "09:15", 8);
        meeting(oak, "Sales figures", "Paul", 12, today, "10:00", "11:00", 1);
        meeting(birch, "Interview with Ada", "Leo", 3, today, "09:00", "10:00", 1);
        meeting(birch, "Design review", "Nina", 6, tomorrow, "14:00", "15:00", 1);
        meeting(cedar, "One to one", "Marta", 2, tomorrow, "14:00", "15:30", 1);
        meeting(oak, "Training", "Paul", 18, tomorrow, "13:30", "16:00", 1);

        request("Budget", "Karl", 15, tomorrow, "14:00", "15:00", Priority.NORMAL);
        request("Client call", "Ines", 5, tomorrow, "14:00", "15:00", Priority.NORMAL);
        request("Quick chat", "Omar", 3, tomorrow, "14:00", "14:30", Priority.LOW);

        talk("The history of our company", "Karl", "09:00", "12:00");
        talk("Tests that help", "Nina", "09:15", "10:00");
        talk("Drawing before coding", "Leo", "10:00", "10:45");
        talk("Inside a database", "Omar", "10:30", "11:30");
        talk("Passwords, again", "Ines", "11:30", "12:15");
        talk("Your first year here", "Teresa", "12:00", "13:00");
    }

    private void meeting(
            Room room, String title, String who, int people, LocalDate day, String from, String to, int weeks) {
        bookings.book(new NewMeeting(
                room.getId(), title, who, people, day, LocalTime.parse(from), LocalTime.parse(to), weeks));
    }

    private void request(
            String title, String who, int people, LocalDate day, String from, String to, Priority priority) {
        waiting.ask(new NewRequest(
                title, who, people, day, LocalTime.parse(from), LocalTime.parse(to), priority));
    }

    private void talk(String title, String speaker, String from, String to) {
        talks.save(new Talk(title, speaker, LocalTime.parse(from), LocalTime.parse(to)));
    }
}
