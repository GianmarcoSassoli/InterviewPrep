package com.shelter.dto;

import java.time.LocalDate;

public record NewVisit(Long petId, String visitor, LocalDate day) {
}
