package com.recipes;

import com.recipes.model.Ingredient;
import com.recipes.model.Meal;
import com.recipes.model.Recipe;
import com.recipes.repository.MealRepository;
import com.recipes.repository.RecipeRepository;
import com.recipes.service.PantryService;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("recipes.sample-data")
class SampleData implements CommandLineRunner {

    private final RecipeRepository recipes;
    private final MealRepository meals;
    private final PantryService pantry;

    SampleData(RecipeRepository recipes, MealRepository meals, PantryService pantry) {
        this.recipes = recipes;
        this.meals = meals;
        this.pantry = pantry;
    }

    @Override
    public void run(String... args) {
        Recipe pancakes = recipe("Pancakes", 4, 10, 20,
                grams("flour", 250), millilitres("milk", 500), pieces("egg", 3), grams("butter", 40));
        Recipe pizza = recipe("Pizza", 4, 40, 15,
                grams("flour", 500), grams("tomato", 400), grams("mozzarella", 300));
        recipe("Omelette", 2, 5, 10, pieces("egg", 4), grams("butter", 20));
        recipe("Fruit salad", 4, 20, null, pieces("apple", 2), pieces("banana", 2), pieces("orange", 3));
        recipe("Tomato soup", 4, 15, 30, grams("tomato", 800), pieces("onion", 1), millilitres("cream", 100));
        recipe("Apple pie", 6, 30, 50,
                grams("flour", 300), pieces("apple", 5), grams("butter", 150), grams("sugar", 120));

        meals.save(new Meal(pancakes, 4));
        meals.save(new Meal(pizza, 6));

        List.of("butter", "egg", "salt", "olive oil").forEach(pantry::add);
    }

    private Recipe recipe(String name, int people, int prep, Integer cooking, Ingredient... ingredients) {
        return recipes.save(new Recipe(name, people, prep, cooking, List.of(ingredients)));
    }

    private Ingredient grams(String name, double quantity) {
        return new Ingredient(name, quantity, "g");
    }

    private Ingredient millilitres(String name, double quantity) {
        return new Ingredient(name, quantity, "ml");
    }

    private Ingredient pieces(String name, double quantity) {
        return new Ingredient(name, quantity, "");
    }
}
