package com.recipes.repository;

import com.recipes.model.Meal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MealRepository extends JpaRepository<Meal, Long> {

    List<Meal> findAllByOrderByIdAsc();
}
