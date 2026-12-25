package com.rooms.dto;

import java.time.LocalDate;
import java.util.List;

/** What happens in the rooms on a day, and how many of them are needed at the same time. */
public record DayView(LocalDate day, List<RoomDay> rooms, int roomsNeeded) {

    public record RoomDay(Long id, String name, int seats, List<MeetingView> meetings) {
    }
}
