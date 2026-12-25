package com.recipes.controller;

import com.recipes.dto.RecipeCard;
import com.recipes.dto.RecipePage;
import com.recipes.service.RecipeService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recipes")
class RecipeController {

    private final RecipeService recipes;

    RecipeController(RecipeService recipes) {
        this.recipes = recipes;
    }

    @GetMapping
    List<RecipeCard> all() {
        return recipes.all();
    }

    @GetMapping("/ready")
    List<RecipeCard> ready() {
        return recipes.ready();
    }

    @GetMapping("/{id}")
    RecipePage open(@PathVariable long id, @RequestParam int people) {
        return recipes.open(id, people);
    }
}
