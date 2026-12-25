package com.delivery;

import com.delivery.dto.Choice;
import com.delivery.dto.NewOrder;
import com.delivery.model.Courier;
import com.delivery.model.Dish;
import com.delivery.model.Position;
import com.delivery.repository.CourierRepository;
import com.delivery.repository.DishRepository;
import com.delivery.service.OrderService;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("delivery.sample-data")
class SampleData implements CommandLineRunner {

    private final DishRepository dishes;
    private final CourierRepository couriers;
    private final OrderService orders;

    SampleData(DishRepository dishes, CourierRepository couriers, OrderService orders) {
        this.dishes = dishes;
        this.couriers = couriers;
        this.orders = orders;
    }

    @Override
    public void run(String... args) {
        Dish margherita = dish("Margherita", "7.50", 12);
        Dish calzone = dish("Calzone", "9.00", 18);
        Dish salad = dish("Green salad", "5.00", 4);
        dish("Lasagne", "10.50", 25);
        dish("Tiramisu", "4.50", 2);

        couriers.save(new Courier("Bianca", new Position(0, 0)));
        couriers.save(new Courier("Samir", new Position(5, 5)));
        couriers.save(new Courier("Teo", new Position(8, 3)));

        LocalTime evening = LocalTime.of(20, 15);
        orders.place(new NewOrder("Family Riva", new Position(11, 0), evening,
                List.of(new Choice(margherita.getId(), 2), new Choice(calzone.getId(), 1))));
        orders.place(new NewOrder("Olga", new Position(3, 6), evening.plusMinutes(10),
                List.of(new Choice(salad.getId(), 1))));
    }

    private Dish dish(String name, String price, int minutes) {
        return dishes.save(new Dish(name, new BigDecimal(price), minutes));
    }
}
