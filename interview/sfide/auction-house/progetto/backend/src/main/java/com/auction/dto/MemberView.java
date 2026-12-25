package com.auction.dto;

import java.math.BigDecimal;

public record MemberView(Long id, String name, BigDecimal money) {
}
