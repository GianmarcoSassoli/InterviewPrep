package com.delivery.dto;

import com.delivery.model.Position;
import java.time.LocalTime;
import java.util.List;

/** The time is the one of the order, on the clock of the restaurant. */
public record NewOrder(String customer, Position address, LocalTime time, List<Choice> choices) {
}
