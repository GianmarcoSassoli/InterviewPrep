package com.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NewStandingOrder(String recipient, BigDecimal amount, LocalDate firstDay) {
}
