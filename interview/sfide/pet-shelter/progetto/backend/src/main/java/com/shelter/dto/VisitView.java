package com.shelter.dto;

import java.time.LocalDate;

public record VisitView(Long id, String pet, String visitor, LocalDate day) {
}
