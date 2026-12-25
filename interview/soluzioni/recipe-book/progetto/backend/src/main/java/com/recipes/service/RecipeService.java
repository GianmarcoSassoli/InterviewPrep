package com.recipes.service;

import com.recipes.dto.RecipeCard;
import com.recipes.dto.RecipePage;
import com.recipes.error.NotFoundException;
import com.recipes.model.Ingredient;
import com.recipes.model.Recipe;
import com.recipes.repository.RecipeRepository;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class RecipeService {

    private final RecipeRepository recipes;
    private final PantryService pantry;

    RecipeService(RecipeRepository recipes, PantryService pantry) {
        this.recipes = recipes;
        this.pantry = pantry;
    }

    public List<RecipeCard> all() {
        return recipes.findAllByOrderByNameAsc().stream().map(this::card).toList();
    }

    public RecipePage open(long recipeId, int people) {
        if (people < 1) {
            throw new IllegalArgumentException("Choose at least one person");
        }
        Recipe recipe = find(recipeId);
        List<Ingredient> ingredients = recipe.getIngredients().stream()
                .map(i -> new Ingredient(i.name(), recipe.quantityFor(i, people), i.unit()))
                .toList();
        return new RecipePage(recipe.getId(), recipe.getName(), people, minutes(recipe), ingredients);
    }

    /** The recipes with all the ingredients already at home. */
    public List<RecipeCard> ready() {
        Set<String> atHome = pantry.names();
        return recipes.findAllByOrderByNameAsc().stream()
                .filter(recipe -> atHome.containsAll(names(recipe)))
                .map(this::card)
                .toList();
    }

    public Recipe find(long recipeId) {
        return recipes.findById(recipeId).orElseThrow(() -> new NotFoundException("Recipe", recipeId));
    }

    private int minutes(Recipe recipe) {
        Integer cooking = recipe.getCookMinutes();
        return recipe.getPrepMinutes() + (cooking == null ? 0 : cooking);
    }

    private List<String> names(Recipe recipe) {
        return recipe.getIngredients().stream().map(Ingredient::name).toList();
    }

    private RecipeCard card(Recipe recipe) {
        return new RecipeCard(recipe.getId(), recipe.getName());
    }
}
