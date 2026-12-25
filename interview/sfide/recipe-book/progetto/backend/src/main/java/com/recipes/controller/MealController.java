package com.recipes.controller;

import com.recipes.dto.MealView;
import com.recipes.dto.NewMeal;
import com.recipes.dto.ShoppingItem;
import com.recipes.service.MealService;
import com.recipes.service.ShoppingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class MealController {

    private final MealService meals;
    private final ShoppingService shopping;

    MealController(MealService meals, ShoppingService shopping) {
        this.meals = meals;
        this.shopping = shopping;
    }

    @GetMapping("/meals")
    List<MealView> all() {
        return meals.all();
    }

    @PostMapping("/meals")
    @ResponseStatus(HttpStatus.CREATED)
    MealView add(@RequestBody NewMeal request) {
        return meals.add(request);
    }

    @DeleteMapping("/meals/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@PathVariable long id) {
        meals.remove(id);
    }

    @GetMapping("/shopping-list")
    List<ShoppingItem> shoppingList() {
        return shopping.list();
    }
}
