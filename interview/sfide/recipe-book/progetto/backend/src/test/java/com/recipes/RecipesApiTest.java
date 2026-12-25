package com.recipes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class RecipesApiTest extends RecipesTest {

    @Autowired MockMvc api;

    @Test
    void aRecipeCanBeAddedToTheMenu() throws Exception {
        String body = "{\"recipeId\": %d, \"people\": 3}".formatted(recipe("Pizza").getId());

        api.perform(post("/api/meals").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.recipe").value("Pizza"));
    }

    @Test
    void anUnknownRecipeIsNotFound() throws Exception {
        api.perform(get("/api/recipes/999999").param("people", "4")).andExpect(status().isNotFound());
    }

    @Test
    void nobodyCannotEat() throws Exception {
        api.perform(get("/api/recipes/{id}", recipe("Pizza").getId()).param("people", "0"))
                .andExpect(status().isBadRequest());
    }
}
