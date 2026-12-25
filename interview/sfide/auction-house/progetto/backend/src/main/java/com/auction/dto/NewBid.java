package com.auction.dto;

import java.math.BigDecimal;

/** An offer: the most that the member would pay. */
public record NewBid(Long memberId, BigDecimal max) {
}
