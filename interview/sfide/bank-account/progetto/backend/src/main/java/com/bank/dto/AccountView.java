package com.bank.dto;

import java.math.BigDecimal;

public record AccountView(
        Long id,
        String name,
        BigDecimal balance,
        BigDecimal spentThisMonth,
        BigDecimal monthlyLimit) {
}
