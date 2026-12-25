package com.entry.dto;

import java.time.LocalDateTime;

public record EntryView(Long id, String code, String holder, LocalDateTime enteredAt, LocalDateTime leftAt) {
}
