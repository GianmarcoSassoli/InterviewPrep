package com.store.dto;

/** A product on the website. Available is the sum of all the warehouses. */
public record ProductView(Long id, String name, int price, int available) {
}
