package com.delivery.service;

import com.delivery.dto.Choice;
import com.delivery.dto.NewOrder;
import com.delivery.dto.OrderView;
import com.delivery.error.ConflictException;
import com.delivery.error.NotFoundException;
import com.delivery.model.Courier;
import com.delivery.model.Dish;
import com.delivery.model.FoodOrder;
import com.delivery.model.OrderLine;
import com.delivery.model.OrderStatus;
import com.delivery.repository.FoodOrderRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final FoodOrderRepository orders;
    private final MenuService menu;
    private final CourierService couriers;
    private final OpeningHours hours;
    private final TownMap town;

    OrderService(
            FoodOrderRepository orders,
            MenuService menu,
            CourierService couriers,
            OpeningHours hours,
            TownMap town) {
        this.orders = orders;
        this.menu = menu;
        this.couriers = couriers;
        this.hours = hours;
        this.town = town;
    }

    public List<OrderView> all() {
        return orders.findAllByOrderByIdDesc().stream().map(this::view).toList();
    }

    @Transactional
    public OrderView place(NewOrder request) {
        if (!hours.isOpen(request.time())) {
            throw new ConflictException("The restaurant is closed");
        }
        if (request.choices().isEmpty()) {
            throw new IllegalArgumentException("Choose at least one dish");
        }
        int ride = town.minutes(CourierService.RESTAURANT, request.address())
                .orElseThrow(() -> new IllegalArgumentException("There is no street there"));

        List<OrderLine> lines = new ArrayList<>();
        int cooking = 0;
        for (Choice choice : request.choices()) {
            Dish dish = menu.find(choice.dishId());
            lines.add(new OrderLine(dish.getId(), dish.getName(), dish.getPrice(), choice.quantity()));
            cooking += dish.getMinutes();
        }

        Courier courier = couriers.closest();
        courier.setBusy(true);
        int ready = Math.max(cooking, couriers.minutesToRestaurant(courier));
        return view(orders.save(
                new FoodOrder(request.customer().strip(), request.address(), courier, ready + ride, lines)));
    }

    /** The food is at the door: the courier is there too, and can take another order. */
    @Transactional
    public void deliver(long orderId) {
        FoodOrder order = open(orderId);
        order.setStatus(OrderStatus.DELIVERED);
        order.getCourier().setPosition(order.getAddress());
        order.getCourier().setBusy(false);
    }

    @Transactional
    public void cancel(long orderId) {
        FoodOrder order = open(orderId);
        order.setStatus(OrderStatus.CANCELLED);
    }

    private FoodOrder open(long orderId) {
        FoodOrder order = orders.findById(orderId).orElseThrow(() -> new NotFoundException("Order", orderId));
        if (order.getStatus() != OrderStatus.PLACED) {
            throw new ConflictException("This order is already " + order.getStatus().name().toLowerCase());
        }
        return order;
    }

    private BigDecimal total(FoodOrder order) {
        BigDecimal total = BigDecimal.ZERO;
        for (OrderLine line : order.getLines()) {
            BigDecimal price = menu.find(line.dishId()).getPrice();
            total = total.add(price.multiply(BigDecimal.valueOf(line.quantity())));
        }
        return total;
    }

    private OrderView view(FoodOrder order) {
        return new OrderView(
                order.getId(),
                order.getCustomer(),
                order.getCourier().getName(),
                order.getMinutes(),
                order.getLines().stream().map(line -> line.quantity() + " " + line.dish()).toList(),
                total(order),
                order.getStatus());
    }
}
