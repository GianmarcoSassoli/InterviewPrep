package com.alerts;

import java.time.LocalDateTime;

/** The price of a stock at a moment, in cents. */
public record PriceUpdate(String stock, long price, LocalDateTime time) {}
