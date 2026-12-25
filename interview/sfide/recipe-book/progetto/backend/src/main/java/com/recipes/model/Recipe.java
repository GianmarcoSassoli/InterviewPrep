package com.recipes.model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.List;

@Entity
@Table(name = "recipes")
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    /** The quantities of the ingredients are for this number of people. */
    private int people;

    private int prepMinutes;

    /** Null if nothing has to be cooked. */
    private Integer cookMinutes;

    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn
    private List<Ingredient> ingredients;

    protected Recipe() {
    }

    public Recipe(
            String name, int people, int prepMinutes, Integer cookMinutes, List<Ingredient> ingredients) {
        this.name = name;
        this.people = people;
        this.prepMinutes = prepMinutes;
        this.cookMinutes = cookMinutes;
        this.ingredients = ingredients;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPeople() {
        return people;
    }

    public int getPrepMinutes() {
        return prepMinutes;
    }

    public Integer getCookMinutes() {
        return cookMinutes;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    /** How much of an ingredient is needed for another number of people. */
    public double quantityFor(Ingredient ingredient, int otherPeople) {
        return ingredient.quantity() * otherPeople / people;
    }
}
