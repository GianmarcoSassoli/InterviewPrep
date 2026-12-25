package com.entry.dto;

import java.time.LocalDate;

/** The guest list of a day, as it is written: one guest for each line. */
public record NewGuests(LocalDate day, String list) {
}
