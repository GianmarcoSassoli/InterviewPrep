package com.entry.dto;

import com.entry.model.Rush;
import java.time.LocalDate;
import java.util.List;

/** A day of the festival. The rush is null if nobody came in. */
public record DayView(LocalDate day, List<TicketView> tickets, List<EntryView> entries, Rush rush) {
}
