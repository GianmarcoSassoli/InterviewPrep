package com.bank.dto;

import java.math.BigDecimal;

public record NewPayment(String recipient, BigDecimal amount) {
}
