package com.rooms.service;

import com.rooms.dto.DayView;
import com.rooms.dto.DayView.RoomDay;
import com.rooms.dto.MeetingView;
import com.rooms.dto.SeriesView;
import com.rooms.model.Meeting;
import com.rooms.model.Room;
import com.rooms.repository.MeetingRepository;
import com.rooms.repository.RoomRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class CalendarService {

    private final RoomRepository rooms;
    private final MeetingRepository meetings;
    private final RoomCounter counter;
    private final OfficeTime time;
    private final Views views;

    public CalendarService(
            RoomRepository rooms,
            MeetingRepository meetings,
            RoomCounter counter,
            OfficeTime time,
            Views views) {
        this.rooms = rooms;
        this.meetings = meetings;
        this.counter = counter;
        this.time = time;
        this.views = views;
    }

    public DayView day(LocalDate day) {
        List<Meeting> ofTheDay =
                meetings.findByStartsAtGreaterThanEqualAndStartsAtLessThanOrderByRoomIdDescStartsAtAsc(
                        time.at(day, LocalTime.MIDNIGHT), time.at(day.plusDays(1), LocalTime.MIDNIGHT));
        List<RoomDay> list = rooms.findAllByOrderBySeatsAsc().stream()
                .map(room -> new RoomDay(room.getId(), room.getName(), room.getSeats(), in(room, ofTheDay)))
                .toList();
        return new DayView(day, list, counter.neededFor(ofTheDay));
    }

    private List<MeetingView> in(Room room, List<Meeting> ofTheDay) {
        return ofTheDay.stream()
                .filter(meeting -> meeting.getRoom().getId().equals(room.getId()))
                .map(views::of)
                .toList();
    }

    /** The weekly series, each with all its meetings. */
    public List<SeriesView> series() {
        return meetings.findBySeriesIsNotNullOrderByStartsAtAsc().stream()
                .map(views::of)
                .collect(Collectors.groupingBy(MeetingView::series, LinkedHashMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> new SeriesView(
                        entry.getKey(), entry.getValue().getFirst().title(), entry.getValue()))
                .toList();
    }
}
