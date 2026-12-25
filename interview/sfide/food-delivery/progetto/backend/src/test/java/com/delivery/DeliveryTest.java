package com.delivery;

import com.delivery.dto.Choice;
import com.delivery.dto.NewOrder;
import com.delivery.dto.OrderView;
import com.delivery.model.Courier;
import com.delivery.model.Dish;
import com.delivery.model.Position;
import com.delivery.repository.CourierRepository;
import com.delivery.repository.DishRepository;
import com.delivery.repository.FoodOrderRepository;
import com.delivery.service.CourierService;
import com.delivery.service.OrderService;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with one courier, who is waiting in the restaurant, and two dishes. */
@SpringBootTest(properties = "delivery.sample-data=false")
abstract class DeliveryTest {

    static final Position NEXT_DOOR = new Position(6, 2);
    static final LocalTime EVENING = LocalTime.of(20, 0);

    @Autowired DishRepository dishes;
    @Autowired CourierRepository courierRepository;
    @Autowired FoodOrderRepository orderRepository;
    @Autowired OrderService orders;

    Dish pizza;
    Dish salad;

    @BeforeEach
    void quietEvening() {
        orderRepository.deleteAll();
        courierRepository.deleteAll();
        dishes.deleteAll();
        pizza = dishes.save(new Dish("Pizza", new BigDecimal("8.00"), 12));
        salad = dishes.save(new Dish("Salad", new BigDecimal("5.00"), 4));
        courier("Teo", CourierService.RESTAURANT);
    }

    void courier(String name, Position position) {
        courierRepository.save(new Courier(name, position));
    }

    OrderView order(Position address, Choice... choices) {
        return orders.place(new NewOrder("Olga", address, EVENING, List.of(choices)));
    }

    Choice one(Dish dish) {
        return new Choice(dish.getId(), 1);
    }
}
