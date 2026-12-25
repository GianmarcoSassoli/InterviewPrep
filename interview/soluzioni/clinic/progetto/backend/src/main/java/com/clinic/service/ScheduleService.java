package com.clinic.service;

import com.clinic.model.Appointment;
import com.clinic.model.Doctor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {

    /** A visit can start every quarter of an hour. */
    private static final int STEP = 15;

    /** When a visit of this length can start. An urgent one does not have to wait for a free moment. */
    public List<LocalTime> startTimes(Doctor doctor, LocalDate day, int minutes, boolean urgent) {
        List<Appointment> busy = urgent ? List.of() : doctor.visitsOn(day);
        LocalDateTime closing = day.atTime(doctor.getClosesAt());

        List<LocalTime> times = new ArrayList<>();
        LocalDateTime free = day.atTime(doctor.getOpensAt());
        for (Appointment visit : busy) {
            addTimes(times, free, visit.getStart(), minutes);
            free = latest(free, visit.end());
        }
        addTimes(times, free, closing, minutes);
        return times;
    }

    /** Adds all the times that leave enough room for the visit between two moments. */
    private void addTimes(List<LocalTime> times, LocalDateTime from, LocalDateTime to, int minutes) {
        LocalDateTime start = from;
        while (!start.plusMinutes(minutes).isAfter(to)) {
            times.add(start.toLocalTime());
            start = start.plusMinutes(STEP);
        }
    }

    private LocalDateTime latest(LocalDateTime one, LocalDateTime other) {
        return one.isAfter(other) ? one : other;
    }
}
