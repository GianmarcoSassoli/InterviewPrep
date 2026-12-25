package com.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Two payments that look like the same one. */
public record DoublePayment(String recipient, BigDecimal amount, LocalDate firstDay, LocalDate secondDay) {
}
