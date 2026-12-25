package com.parking.dto;

import com.parking.model.VehicleKind;

/** A vehicle at the entrance. */
public record EntryRequest(String plate, VehicleKind kind, boolean resident) {
}
