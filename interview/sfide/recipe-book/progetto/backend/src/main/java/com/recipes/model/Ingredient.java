package com.recipes.model;

import jakarta.persistence.Embeddable;

/** An ingredient of a recipe, for the number of people of the recipe. */
@Embeddable
public record Ingredient(String name, double quantity, String unit) {
}
