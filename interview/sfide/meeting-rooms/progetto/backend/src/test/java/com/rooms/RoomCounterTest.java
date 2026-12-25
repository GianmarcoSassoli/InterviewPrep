package com.rooms;

import static org.assertj.core.api.Assertions.assertThat;

import com.rooms.model.Meeting;
import com.rooms.model.Room;
import com.rooms.service.RoomCounter;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class RoomCounterTest {

    private final RoomCounter counter = new RoomCounter();

    @Test
    void anEmptyDayNeedsNoRooms() {
        assertThat(counter.neededFor(List.of())).isZero();
    }

    @Test
    void meetingsAtTheSameTimeNeedMoreRooms() {
        assertThat(counter.neededFor(List.of(
                        meeting("09:00", "11:00"), meeting("10:00", "12:00"), meeting("11:30", "13:00"))))
                .isEqualTo(2);
    }

    @Test
    void aRoomIsFreeAsSoonAsAMeetingEnds() {
        assertThat(counter.neededFor(List.of(
                        meeting("11:00", "12:00"), meeting("10:00", "11:00"), meeting("09:00", "10:00"))))
                .isEqualTo(1);
    }

    private Meeting meeting(String from, String to) {
        Instant start = Instant.parse("2027-03-15T" + from + ":00Z");
        Instant end = Instant.parse("2027-03-15T" + to + ":00Z");
        return new Meeting(new Room("Birch", 8), "Budget", "Leo", 3, start, end, null);
    }
}
