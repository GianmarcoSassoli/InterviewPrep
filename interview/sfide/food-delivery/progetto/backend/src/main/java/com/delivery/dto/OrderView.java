package com.delivery.dto;

import com.delivery.model.OrderStatus;
import java.math.BigDecimal;
import java.util.List;

public record OrderView(
        Long id,
        String customer,
        String courier,
        int minutes,
        List<String> dishes,
        BigDecimal total,
        OrderStatus status) {
}
