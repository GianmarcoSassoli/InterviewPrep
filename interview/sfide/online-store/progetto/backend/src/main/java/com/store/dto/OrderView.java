package com.store.dto;

import com.store.model.Purchase;
import java.time.Instant;
import java.util.List;

/** All prices are in cents. */
public record OrderView(
        Long id, String customer, Instant createdAt, int total, List<Line> lines, List<ParcelView> parcels) {

    public record Line(String product, int quantity, int unitPrice) {
    }

    public record ParcelView(String warehouse, String product, int pieces) {
    }

    public static OrderView of(Purchase purchase) {
        return new OrderView(
                purchase.getId(),
                purchase.getCustomer(),
                purchase.getCreatedAt(),
                purchase.getTotal(),
                purchase.getLines().stream()
                        .map(line -> new Line(
                                line.getProduct().getName(), line.getQuantity(), line.getProduct().getPrice()))
                        .toList(),
                purchase.getParcels().stream()
                        .map(parcel -> new ParcelView(
                                parcel.getWarehouse(), parcel.getProduct(), parcel.getPieces()))
                        .toList());
    }
}
