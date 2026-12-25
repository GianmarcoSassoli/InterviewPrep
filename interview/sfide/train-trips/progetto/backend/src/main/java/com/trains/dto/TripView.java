package com.trains.dto;

import java.util.List;

public record TripView(List<LegView> legs) {
}
