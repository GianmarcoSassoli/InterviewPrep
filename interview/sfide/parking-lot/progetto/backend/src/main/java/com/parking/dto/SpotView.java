package com.parking.dto;

import com.parking.model.Spot;
import com.parking.model.VehicleKind;

/** A space on the map. */
public record SpotView(String code, VehicleKind kind, boolean taken) {

    public static SpotView of(Spot spot) {
        return new SpotView(spot.getCode(), spot.getKind(), spot.isTaken());
    }
}
