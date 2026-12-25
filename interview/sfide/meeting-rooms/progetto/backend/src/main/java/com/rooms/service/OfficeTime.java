package com.rooms.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import org.springframework.stereotype.Component;

/** Moments are saved in the database as instants. People read the clock on the wall of the office. */
@Component
public class OfficeTime {

    private static final ZoneId OFFICE = ZoneId.of("Europe/Rome");

    public Instant at(LocalDate day, LocalTime time) {
        return day.atTime(time).atZone(OFFICE).toInstant();
    }

    public LocalDateTime clock(Instant moment) {
        return LocalDateTime.ofInstant(moment, OFFICE);
    }
}
