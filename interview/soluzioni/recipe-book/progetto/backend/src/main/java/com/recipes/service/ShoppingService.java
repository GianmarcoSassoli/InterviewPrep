package com.recipes.service;

import com.recipes.dto.ShoppingItem;
import com.recipes.model.Ingredient;
import com.recipes.model.Meal;
import com.recipes.model.Recipe;
import com.recipes.repository.MealRepository;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.stereotype.Service;

@Service
public class ShoppingService {

    private final MealRepository meals;
    private final PantryService pantry;

    ShoppingService(MealRepository meals, PantryService pantry) {
        this.meals = meals;
        this.pantry = pantry;
    }

    /** What to buy for all the meals of the week, without what is already at home. */
    public List<ShoppingItem> list() {
        Set<String> atHome = pantry.names();
        Map<String, ShoppingItem> items = new TreeMap<>();
        for (Meal meal : meals.findAllByOrderByIdAsc()) {
            Recipe recipe = meal.getRecipe();
            for (Ingredient ingredient : recipe.getIngredients()) {
                if (!atHome.contains(ingredient.name())) {
                    double quantity = recipe.quantityFor(ingredient, meal.getPeople());
                    ShoppingItem item = new ShoppingItem(ingredient.name(), quantity, ingredient.unit());
                    items.merge(item.name(), item, ShoppingItem::plus);
                }
            }
        }
        return List.copyOf(items.values());
    }
}
