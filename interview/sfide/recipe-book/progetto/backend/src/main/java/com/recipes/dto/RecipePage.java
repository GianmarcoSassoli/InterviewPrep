package com.recipes.dto;

import com.recipes.model.Ingredient;
import java.util.List;

/** A recipe with the quantities for the number of people who eat. */
public record RecipePage(Long id, String name, int people, int minutes, List<Ingredient> ingredients) {
}
