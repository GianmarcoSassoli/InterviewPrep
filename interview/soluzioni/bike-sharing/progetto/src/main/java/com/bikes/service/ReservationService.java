package com.bikes.service;

import com.bikes.model.Bike;
import com.bikes.repository.BikeRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Keeps a bike for a customer who is on the way. */
@Service
@Transactional
public class ReservationService {

    private static final int MINUTES = 10;

    private final BikeRepository bikes;
    private final Clock clock;

    public ReservationService(BikeRepository bikes, Clock clock) {
        this.bikes = bikes;
        this.clock = clock;
    }

    public void reserve(String customer, String bikeCode) {
        LocalDateTime now = LocalDateTime.now(clock);
        Bike bike = bikes.findByCode(bikeCode).orElseThrow();
        if (!bike.isAvailable(now)) {
            throw new ConflictException("Bike " + bikeCode + " is not available");
        }
        bikes.findByReservedBy(customer).forEach(Bike::cancelReservation);
        bike.reserve(customer, now.plusMinutes(MINUTES));
    }

    public void cancel(String customer, String bikeCode) {
        Bike bike = bikes.findByCode(bikeCode).orElseThrow();
        if (customer.equals(bike.getReservedBy())) {
            bike.cancelReservation();
        }
    }
}
