package com.rooms;

import static org.assertj.core.api.Assertions.assertThat;

import com.rooms.dto.MeetingView;
import com.rooms.dto.NewRequest;
import com.rooms.dto.RequestView;
import com.rooms.model.Priority;
import com.rooms.service.CalendarService;
import com.rooms.service.WaitingService;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class WaitingServiceTest extends RoomsTest {

    @Autowired WaitingService waiting;
    @Autowired CalendarService calendar;

    @Test
    void aCancelledMeetingGivesTheRoomToWhoIsWaiting() {
        MeetingView budget = book("Budget", MONDAY, "10:00", "11:00");
        ask("Interview", 3);

        bookings.cancel(budget.id());

        assertThat(calendar.day(MONDAY).rooms().getFirst().meetings())
                .extracting(MeetingView::title)
                .containsExactly("Interview");
        assertThat(waiting.all()).isEmpty();
    }

    @Test
    void aSmallRoomIsNotForALargeMeeting() {
        MeetingView budget = book("Budget", MONDAY, "10:00", "11:00");
        ask("All hands", 30);

        bookings.cancel(budget.id());

        assertThat(calendar.day(MONDAY).rooms().getFirst().meetings()).isEmpty();
        assertThat(waiting.all()).extracting(RequestView::title).containsExactly("All hands");
    }

    private void ask(String title, int people) {
        waiting.ask(new NewRequest(
                title, "Leo", people, MONDAY, LocalTime.of(10, 0), LocalTime.of(10, 30), Priority.NORMAL));
    }
}
