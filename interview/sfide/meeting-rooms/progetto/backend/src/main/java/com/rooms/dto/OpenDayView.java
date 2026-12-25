package com.rooms.dto;

import com.rooms.model.Talk;
import java.util.List;

/** The talks that people proposed and those chosen for the programme. */
public record OpenDayView(List<Talk> proposed, List<Talk> programme) {
}
