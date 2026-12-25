package com.clinic.dto;

import com.clinic.model.Appointment;
import java.math.BigDecimal;
import java.time.LocalTime;

/** A visit in the day of a doctor. */
public record VisitView(
        Long id, LocalTime from, LocalTime to, String patient, String phone, boolean urgent, BigDecimal price) {

    public static VisitView of(Appointment visit) {
        return new VisitView(
                visit.getId(),
                visit.getStart().toLocalTime(),
                visit.end().toLocalTime(),
                visit.getPatient(),
                visit.getPhone(),
                visit.isUrgent(),
                visit.getPrice());
    }
}
