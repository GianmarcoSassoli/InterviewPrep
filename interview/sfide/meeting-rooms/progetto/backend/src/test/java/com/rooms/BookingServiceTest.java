package com.rooms;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.rooms.dto.MeetingView;
import com.rooms.dto.NewMeeting;
import com.rooms.dto.SeriesView;
import com.rooms.error.ConflictException;
import com.rooms.service.CalendarService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class BookingServiceTest extends RoomsTest {

    @Autowired CalendarService calendar;

    @Test
    void aRoomHostsOneMeetingAtATime() {
        book("Budget", MONDAY, "10:00", "11:00");

        assertThatThrownBy(() -> book("Interview", MONDAY, "10:30", "11:30"))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void aMeetingCanStartWhenAnotherEnds() {
        book("Budget", MONDAY, "10:00", "11:00");

        assertThat(book("Interview", MONDAY, "11:00", "12:00").from()).isEqualTo(LocalTime.of(11, 0));
    }

    @Test
    void aMeetingNeedsASeatForEverybody() {
        NewMeeting request = new NewMeeting(
                birch.getId(), "Party", "Teresa", 9, MONDAY, LocalTime.of(17, 0), LocalTime.of(18, 0), 1);

        assertThatThrownBy(() -> bookings.book(request)).isInstanceOf(ConflictException.class);
    }

    @Test
    void aWeeklyMeetingIsBookedEveryWeek() {
        assertThat(bookWeekly("Team meeting", MONDAY, "10:00", "11:00", 2))
                .extracting(MeetingView::day)
                .containsExactly(MONDAY, MONDAY.plusWeeks(1));
    }

    @Test
    void aWeeklyMeetingIsAlwaysAtTheSameTime() {
        List<MeetingView> booked = bookWeekly("Team meeting", MONDAY, "10:00", "11:00", 4);

        assertThat(booked).extracting(MeetingView::from).containsOnly(LocalTime.of(10, 0));
        assertThat(booked).extracting(MeetingView::to).containsOnly(LocalTime.of(11, 0));
    }

    @Test
    void ifOneWeekIsTakenNothingIsBooked() {
        book("Board", MONDAY.plusWeeks(2), "10:30", "12:00");

        assertThatThrownBy(() -> bookWeekly("Team meeting", MONDAY, "10:00", "11:00", 4))
                .isInstanceOf(ConflictException.class);
        assertThat(calendar.series()).isEmpty();
        assertThat(meetings.count()).isEqualTo(1);
    }

    @Test
    void aStoppedSeriesKeepsThePastMeetings() {
        LocalDate tenDaysAgo = LocalDate.now().minusDays(10);
        String series = bookWeekly("Stand-up", tenDaysAgo, "09:00", "09:15", 6).getFirst().series();

        bookings.stop(series);

        List<SeriesView> left = calendar.series();
        assertThat(left).hasSize(1);
        assertThat(left.getFirst().meetings())
                .extracting(MeetingView::day)
                .containsExactly(tenDaysAgo, tenDaysAgo.plusWeeks(1));
    }
}
