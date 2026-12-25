package com.recipes;

import static org.assertj.core.api.Assertions.assertThat;

import com.recipes.dto.PantryItemView;
import org.junit.jupiter.api.Test;

class PantryServiceTest extends RecipesTest {

    @Test
    void nothingIsAtHomeTwice() {
        pantry.add("butter");
        pantry.add(" Butter ");

        assertThat(pantry.all()).extracting(PantryItemView::name).containsExactly("butter");
    }

    @Test
    void whatIsFinishedIsRemoved() {
        pantry.add("butter");

        pantry.remove(pantry.all().getFirst().id());

        assertThat(pantry.all()).isEmpty();
    }
}
