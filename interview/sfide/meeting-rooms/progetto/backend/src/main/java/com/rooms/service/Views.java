package com.rooms.service;

import com.rooms.dto.MeetingView;
import com.rooms.dto.RequestView;
import com.rooms.model.Meeting;
import com.rooms.model.Request;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** Prepares the answers, with the times of the office. */
@Component
class Views {

    private final OfficeTime time;

    Views(OfficeTime time) {
        this.time = time;
    }

    MeetingView of(Meeting meeting) {
        LocalDateTime start = time.clock(meeting.getStartsAt());
        return new MeetingView(
                meeting.getId(),
                meeting.getRoom().getName(),
                meeting.getTitle(),
                meeting.getOrganiser(),
                meeting.getPeople(),
                start.toLocalDate(),
                start.toLocalTime(),
                time.clock(meeting.getEndsAt()).toLocalTime(),
                meeting.getSeries());
    }

    RequestView of(Request request) {
        LocalDateTime start = time.clock(request.getStartsAt());
        return new RequestView(
                request.getId(),
                request.getTitle(),
                request.getOrganiser(),
                request.getPeople(),
                start.toLocalDate(),
                start.toLocalTime(),
                time.clock(request.getEndsAt()).toLocalTime(),
                request.getPriority());
    }
}
