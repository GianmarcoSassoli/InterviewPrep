package com.rooms.service;

import com.rooms.dto.NewRequest;
import com.rooms.dto.RequestView;
import com.rooms.model.Meeting;
import com.rooms.model.Request;
import com.rooms.model.Room;
import com.rooms.repository.MeetingRepository;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WaitingService {

    private static final Logger log = LoggerFactory.getLogger(WaitingService.class);

    private final WaitingList list;
    private final MeetingRepository meetings;
    private final OfficeTime time;
    private final Views views;
    private final AtomicLong lastId = new AtomicLong();

    public WaitingService(WaitingList list, MeetingRepository meetings, OfficeTime time, Views views) {
        this.list = list;
        this.meetings = meetings;
        this.time = time;
        this.views = views;
    }

    public List<RequestView> all() {
        return list.all().stream().map(views::of).toList();
    }

    public RequestView ask(NewRequest request) {
        if (!request.from().isBefore(request.to())) {
            throw new IllegalArgumentException("The meeting must end after it starts");
        }
        Request waiting = new Request(
                lastId.incrementAndGet(),
                request.title(),
                request.organiser(),
                request.people(),
                time.at(request.day(), request.from()),
                time.at(request.day(), request.to()),
                request.priority());
        list.add(waiting);
        return views.of(waiting);
    }

    public void raise(long requestId) {
        list.raise(requestId);
    }

    /** A room has become free: books it for the first request that fits. */
    public void offer(Room room) {
        list.takeFirst(request -> fits(room, request)).ifPresent(request -> {
            meetings.save(new Meeting(
                    room,
                    request.getTitle(),
                    request.getOrganiser(),
                    request.getPeople(),
                    request.getStartsAt(),
                    request.getEndsAt(),
                    null));
            log.info("{} goes to {}", room.getName(), request.getTitle());
        });
    }

    private boolean fits(Room room, Request request) {
        return request.getPeople() <= room.getSeats()
                && !meetings.existsByRoomIdAndStartsAtLessThanAndEndsAtGreaterThan(
                        room.getId(), request.getEndsAt(), request.getStartsAt());
    }
}
