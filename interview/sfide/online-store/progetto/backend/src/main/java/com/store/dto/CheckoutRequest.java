package com.store.dto;

/** The coupon is optional. */
public record CheckoutRequest(String coupon, String card) {
}
