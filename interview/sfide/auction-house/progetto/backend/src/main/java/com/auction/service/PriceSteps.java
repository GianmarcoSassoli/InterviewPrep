package com.auction.service;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/** How much the price goes up with every offer. It depends on how high it already is. */
@Component
public class PriceSteps {

    private static final BigDecimal SMALL = new BigDecimal("5");
    private static final BigDecimal MEDIUM = new BigDecimal("10");
    private static final BigDecimal LARGE = new BigDecimal("25");

    /** The first price that beats the given one. */
    public BigDecimal after(BigDecimal price) {
        return price.add(step(price));
    }

    private BigDecimal step(BigDecimal price) {
        if (price.compareTo(new BigDecimal("100")) < 0) {
            return SMALL;
        }
        return price.compareTo(new BigDecimal("500")) < 0 ? MEDIUM : LARGE;
    }
}
