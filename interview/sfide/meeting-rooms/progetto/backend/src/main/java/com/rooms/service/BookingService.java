package com.rooms.service;

import com.rooms.dto.MeetingView;
import com.rooms.dto.NewMeeting;
import com.rooms.error.ConflictException;
import com.rooms.error.NotFoundException;
import com.rooms.model.Meeting;
import com.rooms.model.Room;
import com.rooms.repository.MeetingRepository;
import com.rooms.repository.RoomRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    private final MeetingRepository meetings;
    private final RoomRepository rooms;
    private final WaitingService waiting;
    private final OfficeTime time;
    private final Views views;

    public BookingService(
            MeetingRepository meetings,
            RoomRepository rooms,
            WaitingService waiting,
            OfficeTime time,
            Views views) {
        this.meetings = meetings;
        this.rooms = rooms;
        this.waiting = waiting;
        this.time = time;
        this.views = views;
    }

    /** Books a meeting, once or every week. */
    public List<MeetingView> book(NewMeeting request) {
        if (!request.from().isBefore(request.to())) {
            throw new IllegalArgumentException("The meeting must end after it starts");
        }
        Room room = rooms.findById(request.roomId())
                .orElseThrow(() -> new NotFoundException("Room", request.roomId()));
        if (request.people() > room.getSeats()) {
            throw new ConflictException(room.getName() + " has only " + room.getSeats() + " seats");
        }
        return bookAll(room, request);
    }

    /** All the weeks or none. */
    @Transactional
    public List<MeetingView> bookAll(Room room, NewMeeting request) {
        String series = request.weeks() > 1 ? UUID.randomUUID().toString() : null;
        List<MeetingView> booked = new ArrayList<>();
        Instant start = time.at(request.day(), request.from());
        Instant end = time.at(request.day(), request.to());
        for (int week = 0; week < request.weeks(); week++) {
            booked.add(bookOne(room, request, start, end, series));
            start = start.plus(Duration.ofDays(7));
            end = end.plus(Duration.ofDays(7));
        }
        log.info("{} books {} for {} weeks", request.organiser(), room.getName(), request.weeks());
        return booked;
    }

    private MeetingView bookOne(Room room, NewMeeting request, Instant start, Instant end, String series) {
        if (meetings.existsByRoomIdAndStartsAtLessThanAndEndsAtGreaterThan(room.getId(), end, start)) {
            throw new ConflictException(room.getName() + " is taken on " + time.clock(start).toLocalDate());
        }
        Meeting meeting = new Meeting(
                room, request.title(), request.organiser(), request.people(), start, end, series);
        return views.of(meetings.save(meeting));
    }

    /** Deletes a meeting and gives the room to somebody who is waiting for one. */
    @Transactional
    public void cancel(Long meetingId) {
        Meeting meeting = meetings.findById(meetingId)
                .orElseThrow(() -> new NotFoundException("Meeting", meetingId));
        meetings.delete(meeting);
        meetings.flush();
        log.info("{} is cancelled", meeting.getTitle());
        waiting.offer(meeting.getRoom());
    }

    /** Stops a weekly series: the meetings already held stay in the calendar. */
    @Transactional
    public void stop(String series) {
        meetings.deleteBySeries(series);
        log.info("Series {} stopped", series);
    }
}
