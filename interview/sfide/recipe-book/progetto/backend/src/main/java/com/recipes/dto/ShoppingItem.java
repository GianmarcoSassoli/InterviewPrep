package com.recipes.dto;

public record ShoppingItem(String name, double quantity, String unit) {

    public ShoppingItem plus(ShoppingItem other) {
        return new ShoppingItem(name, quantity + other.quantity, unit);
    }
}
