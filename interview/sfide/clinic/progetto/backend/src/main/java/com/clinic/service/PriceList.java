package com.clinic.service;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class PriceList {

    private static final BigDecimal PER_MINUTE = new BigDecimal("2.00");
    private static final BigDecimal URGENT = new BigDecimal("30.00");

    public BigDecimal priceOf(int minutes, boolean urgent) {
        BigDecimal price = PER_MINUTE.multiply(BigDecimal.valueOf(minutes));
        return urgent ? price.add(URGENT) : price;
    }
}
