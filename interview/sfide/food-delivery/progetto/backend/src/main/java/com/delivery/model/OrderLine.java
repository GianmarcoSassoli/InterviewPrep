package com.delivery.model;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

/** What was ordered, with the price of that moment. */
@Embeddable
public record OrderLine(Long dishId, String dish, BigDecimal price, int quantity) {
}
