package com.auction.dto;

import java.math.BigDecimal;

public record NewLot(String title, BigDecimal startPrice, int minutes) {
}
