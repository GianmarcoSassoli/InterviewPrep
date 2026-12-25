package com.entry.model;

import java.time.LocalDateTime;

/** How many people came in during a quarter of an hour, and when it started. */
public record Rush(LocalDateTime from, int people) {
}
