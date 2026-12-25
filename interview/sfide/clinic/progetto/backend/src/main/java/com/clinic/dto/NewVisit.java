package com.clinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record NewVisit(
        @NotNull(message = "Choose a doctor") Long doctorId,
        @NotNull(message = "Choose a day") LocalDate day,
        @NotNull(message = "Choose a time") LocalTime time,
        int minutes,
        boolean urgent,
        @NotBlank(message = "Write the name of the patient") String patient,
        @NotBlank(message = "Write a phone number") String phone) {
}
