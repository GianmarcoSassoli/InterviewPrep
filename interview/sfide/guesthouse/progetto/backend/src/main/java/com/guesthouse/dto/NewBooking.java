package com.guesthouse.dto;

import java.time.LocalDate;

public record NewBooking(Long roomId, String guest, int people, LocalDate arrival, LocalDate departure) {
}
