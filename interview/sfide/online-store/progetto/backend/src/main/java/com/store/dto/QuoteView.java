package com.store.dto;

import java.util.List;

/** The summary of a cart before paying. All prices are in cents. */
public record QuoteView(List<Line> lines, int fullPrice, int discount, int total) {

    public record Line(Long productId, String product, int quantity, int price) {
    }
}
