package com.recipes;

import com.recipes.model.Ingredient;
import com.recipes.model.Recipe;
import com.recipes.repository.MealRepository;
import com.recipes.repository.PantryItemRepository;
import com.recipes.repository.RecipeRepository;
import com.recipes.service.PantryService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with an empty book, an empty menu and nothing at home. */
@SpringBootTest(properties = "recipes.sample-data=false")
abstract class RecipesTest {

    @Autowired RecipeRepository recipes;
    @Autowired MealRepository meals;
    @Autowired PantryItemRepository pantryItems;
    @Autowired PantryService pantry;

    @BeforeEach
    void emptyKitchen() {
        meals.deleteAll();
        recipes.deleteAll();
        pantryItems.deleteAll();
    }

    /** A recipe for 4 people that needs 10 minutes and 20 more to cook. */
    Recipe recipe(String name, Ingredient... ingredients) {
        return recipes.save(new Recipe(name, 4, 10, 20, List.of(ingredients)));
    }

    Ingredient grams(String name, double quantity) {
        return new Ingredient(name, quantity, "g");
    }
}
