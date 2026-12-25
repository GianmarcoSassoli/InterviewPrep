package com.delivery.dto;

import java.math.BigDecimal;

public record DishView(Long id, String name, BigDecimal price, int minutes) {
}
