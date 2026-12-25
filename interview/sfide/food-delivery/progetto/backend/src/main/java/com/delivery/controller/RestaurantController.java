package com.delivery.controller;

import com.delivery.dto.CourierView;
import com.delivery.dto.DishView;
import com.delivery.dto.NewPrice;
import com.delivery.service.CourierService;
import com.delivery.service.MenuService;
import com.delivery.service.TownMap;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class RestaurantController {

    private final MenuService menu;
    private final CourierService couriers;
    private final TownMap town;

    RestaurantController(MenuService menu, CourierService couriers, TownMap town) {
        this.menu = menu;
        this.couriers = couriers;
        this.town = town;
    }

    @GetMapping("/menu")
    List<DishView> menu() {
        return menu.menu();
    }

    @PutMapping("/menu/{id}/price")
    DishView changePrice(@PathVariable long id, @RequestBody NewPrice request) {
        return menu.changePrice(id, request.price());
    }

    @GetMapping("/couriers")
    List<CourierView> couriers() {
        return couriers.all();
    }

    @GetMapping("/town")
    List<String> town() {
        return town.rows();
    }
}
