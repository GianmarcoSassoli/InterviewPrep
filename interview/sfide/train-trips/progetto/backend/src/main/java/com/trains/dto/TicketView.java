package com.trains.dto;

import java.time.LocalDateTime;

public record TicketView(
        Long id,
        String passenger,
        String train,
        String from,
        String to,
        LocalDateTime departure) {
}
