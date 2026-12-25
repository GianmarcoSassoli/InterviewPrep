package com.entry.dto;

import java.time.LocalDateTime;

/** A ticket shown at the door. Without a time, the person is arriving now. */
public record NewEntry(String code, LocalDateTime at) {
}
