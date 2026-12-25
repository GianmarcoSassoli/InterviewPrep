package com.parking.dto;

import com.parking.model.Stay;
import com.parking.model.VehicleKind;
import java.math.BigDecimal;
import java.time.Instant;

/** A row of the list of vehicles. The price is what the driver pays by leaving now. */
public record StayView(
        Long id,
        String plate,
        VehicleKind kind,
        boolean resident,
        String spot,
        Instant enteredAt,
        BigDecimal price) {

    public static StayView of(Stay stay, BigDecimal price) {
        return new StayView(
                stay.getId(),
                stay.getPlate(),
                stay.getKind(),
                stay.isResident(),
                stay.getSpot().getCode(),
                stay.getEnteredAt(),
                price);
    }
}
