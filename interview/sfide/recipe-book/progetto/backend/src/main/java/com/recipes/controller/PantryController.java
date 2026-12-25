package com.recipes.controller;

import com.recipes.dto.NewPantryItem;
import com.recipes.dto.PantryItemView;
import com.recipes.service.PantryService;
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
@RequestMapping("/api/pantry")
class PantryController {

    private final PantryService pantry;

    PantryController(PantryService pantry) {
        this.pantry = pantry;
    }

    @GetMapping
    List<PantryItemView> all() {
        return pantry.all();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void add(@RequestBody NewPantryItem request) {
        pantry.add(request.name());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void remove(@PathVariable long id) {
        pantry.remove(id);
    }
}
