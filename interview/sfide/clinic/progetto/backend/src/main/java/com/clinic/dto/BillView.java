package com.clinic.dto;

import com.clinic.model.Appointment;
import java.math.BigDecimal;
import java.time.LocalDate;

/** A visit that still has to be paid. */
public record BillView(
        Long id, String patient, String doctor, LocalDate day, BigDecimal price, BigDecimal due) {

    public static BillView of(Appointment visit) {
        return new BillView(
                visit.getId(),
                visit.getPatient(),
                visit.getDoctor().getName(),
                visit.getStart().toLocalDate(),
                visit.getPrice(),
                visit.due());
    }
}
