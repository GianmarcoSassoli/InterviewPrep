package com.auction.dto;

import com.auction.model.LotStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record LotView(
        Long id,
        String title,
        BigDecimal price,
        String leader,
        Instant endsAt,
        LotStatus status) {
}
