package com.trains.dto;

import java.time.LocalDate;

public record NewTicket(Long trainId, LocalDate day, String from, String to, String passenger) {
}
