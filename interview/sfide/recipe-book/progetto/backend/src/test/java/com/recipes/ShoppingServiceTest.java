package com.recipes;

import static org.assertj.core.api.Assertions.assertThat;

import com.recipes.dto.ShoppingItem;
import com.recipes.model.Meal;
import com.recipes.service.ShoppingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ShoppingServiceTest extends RecipesTest {

    @Autowired ShoppingService shopping;

    @Test
    void withoutMealsThereIsNothingToBuy() {
        assertThat(shopping.list()).isEmpty();
    }

    @Test
    void theListIsForThePeopleOfEveryMeal() {
        meals.save(new Meal(recipe("Pizza", grams("flour", 500), grams("tomato", 400)), 2));

        assertThat(shopping.list())
                .containsExactly(new ShoppingItem("flour", 250, "g"), new ShoppingItem("tomato", 200, "g"));
    }

    @Test
    void theSameIngredientIsAddedUp() {
        meals.save(new Meal(recipe("Pizza", grams("flour", 500)), 4));
        meals.save(new Meal(recipe("Pancakes", grams("flour", 250)), 4));

        assertThat(shopping.list()).containsExactly(new ShoppingItem("flour", 750, "g"));
    }

    @Test
    void whatIsAtHomeIsNotInTheList() {
        meals.save(new Meal(recipe("Pizza", grams("flour", 500), grams("tomato", 400)), 4));
        pantry.add("Tomato");

        assertThat(shopping.list()).containsExactly(new ShoppingItem("flour", 500, "g"));
    }
}
