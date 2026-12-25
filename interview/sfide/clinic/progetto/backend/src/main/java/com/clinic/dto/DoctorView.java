package com.clinic.dto;

import com.clinic.model.Doctor;

public record DoctorView(Long id, String name) {

    public static DoctorView of(Doctor doctor) {
        return new DoctorView(doctor.getId(), doctor.getName());
    }
}
