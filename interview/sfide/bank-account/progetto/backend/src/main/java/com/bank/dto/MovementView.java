package com.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A movement, and how much there was on the account right after it. */
public record MovementView(Long id, LocalDate day, String description, BigDecimal amount, BigDecimal balance) {
}
