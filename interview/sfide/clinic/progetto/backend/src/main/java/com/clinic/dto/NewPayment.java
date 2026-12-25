package com.clinic.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record NewPayment(
        @NotNull(message = "Write an amount")
        @Positive(message = "The amount must be more than zero") BigDecimal amount) {
}
