package com.recipes.service;

import com.recipes.dto.MealView;
import com.recipes.dto.NewMeal;
import com.recipes.model.Meal;
import com.recipes.repository.MealRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MealService {

    private final MealRepository meals;
    private final RecipeService recipes;

    MealService(MealRepository meals, RecipeService recipes) {
        this.meals = meals;
        this.recipes = recipes;
    }

    public List<MealView> all() {
        return meals.findAllByOrderByIdAsc().stream().map(this::view).toList();
    }

    public MealView add(NewMeal request) {
        if (request.people() < 1) {
            throw new IllegalArgumentException("Choose at least one person");
        }
        return view(meals.save(new Meal(recipes.find(request.recipeId()), request.people())));
    }

    public void remove(long mealId) {
        meals.deleteById(mealId);
    }

    private MealView view(Meal meal) {
        return new MealView(meal.getId(), meal.getRecipe().getName(), meal.getPeople());
    }
}
