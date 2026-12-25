package com.rooms.dto;

import java.util.List;

/** All the meetings of a weekly series, past and future. */
public record SeriesView(String series, String title, List<MeetingView> meetings) {
}
