package com.delivery.service;

import com.delivery.dto.CourierView;
import com.delivery.error.ConflictException;
import com.delivery.model.Courier;
import com.delivery.model.Position;
import com.delivery.repository.CourierRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CourierService {

    /** Where the couriers take the food. */
    public static final Position RESTAURANT = new Position(5, 2);

    private final CourierRepository couriers;
    private final TownMap town;

    CourierService(CourierRepository couriers, TownMap town) {
        this.couriers = couriers;
        this.town = town;
    }

    public List<CourierView> all() {
        return couriers.findAllByOrderByNameAsc().stream()
                .map(c -> new CourierView(c.getId(), c.getName(), c.isBusy(), c.getPosition()))
                .toList();
    }

    /** The free courier who gets to the restaurant first. */
    public Courier closest() {
        return couriers.findByBusyFalseOrderByIdAsc().stream()
                .min(Comparator.comparingInt(this::minutesToRestaurant))
                .orElseThrow(() -> new ConflictException("All the couriers are busy"));
    }

    public int minutesToRestaurant(Courier courier) {
        return town.minutes(courier.getPosition(), RESTAURANT).orElse(Integer.MAX_VALUE);
    }
}
