package com.delivery.service;

import com.delivery.dto.DishView;
import com.delivery.error.NotFoundException;
import com.delivery.model.Dish;
import com.delivery.repository.DishRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MenuService {

    private final DishRepository dishes;

    MenuService(DishRepository dishes) {
        this.dishes = dishes;
    }

    public List<DishView> menu() {
        return dishes.findAllByOrderByNameAsc().stream().map(this::view).toList();
    }

    public Dish find(long dishId) {
        return dishes.findById(dishId).orElseThrow(() -> new NotFoundException("Dish", dishId));
    }

    public DishView changePrice(long dishId, BigDecimal price) {
        if (price.signum() <= 0) {
            throw new IllegalArgumentException("A dish is never free");
        }
        Dish dish = find(dishId);
        dish.setPrice(price);
        return view(dishes.save(dish));
    }

    private DishView view(Dish dish) {
        return new DishView(dish.getId(), dish.getName(), dish.getPrice(), dish.getMinutes());
    }
}
