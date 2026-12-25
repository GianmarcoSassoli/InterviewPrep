package com.shelter.dto;

import com.shelter.model.Size;
import com.shelter.model.Species;
import java.time.LocalDate;

public record PetView(Long id, String name, Species species, Size size, String age, LocalDate arrivedOn) {
}
