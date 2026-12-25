package com.recipes;

import static org.assertj.core.api.Assertions.assertThat;

import com.recipes.dto.RecipeCard;
import com.recipes.model.Recipe;
import com.recipes.service.RecipeService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class RecipeServiceTest extends RecipesTest {

    @Autowired RecipeService service;

    @Test
    void theRecipesAreInAlphabeticalOrder() {
        recipe("Pizza");
        recipe("Apple pie");

        assertThat(service.all()).extracting(RecipeCard::name).containsExactly("Apple pie", "Pizza");
    }

    @Test
    void theQuantitiesAreForThePeopleWhoEat() {
        Recipe pizza = recipe("Pizza", grams("flour", 500));

        assertThat(service.open(pizza.getId(), 6).ingredients()).containsExactly(grams("flour", 750));
    }

    @Test
    void theTimeIsToPrepareAndToCook() {
        Recipe pizza = recipe("Pizza");

        assertThat(service.open(pizza.getId(), 4).minutes()).isEqualTo(30);
    }

    @Test
    void someRecipesAreNotCooked() {
        Recipe salad = recipes.save(new Recipe("Salad", 4, 15, null, List.of(grams("tomato", 300))));

        assertThat(service.open(salad.getId(), 4).minutes()).isEqualTo(15);
    }

    @Test
    void aRecipeIsReadyWhenEverythingIsAtHome() {
        recipe("Omelette", grams("egg", 200), grams("butter", 20));
        pantry.add("egg");
        pantry.add("butter");
        pantry.add("salt");

        assertThat(service.ready()).extracting(RecipeCard::name).containsExactly("Omelette");
    }

    @Test
    void aRecipeIsNotReadyIfSomethingIsMissing() {
        recipe("Omelette", grams("egg", 200), grams("butter", 20));
        pantry.add("butter");

        assertThat(service.ready()).isEmpty();
    }
}
