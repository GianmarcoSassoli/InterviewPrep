package com.bank.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record StandingOrderView(Long id, String recipient, BigDecimal amount, List<LocalDate> nextDays) {
}
