package com.entry.dto;

import java.time.LocalDateTime;

public record ShowView(Long id, String artist, LocalDateTime startsAt, LocalDateTime endsAt) {
}
