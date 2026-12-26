package com.bikes.service;

import com.bikes.model.Bike;
import com.bikes.model.Ride;
import com.bikes.model.Station;
import com.bikes.repository.BikeRepository;
import com.bikes.repository.RideRepository;
import com.bikes.repository.StationRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RideService {

    /** The price is in cents. While the bike is out, the end and the price are null. */
    public record RideView(
            String customer, String bike, LocalDateTime start, LocalDateTime end, Integer cents) {

        static RideView of(Ride ride) {
            return new RideView(
                    ride.getCustomer(),
                    ride.getBike().getCode(),
                    ride.getStartedAt(),
                    ride.getEndedAt(),
                    ride.getCents());
        }
    }

    private final RideRepository rides;
    private final BikeRepository bikes;
    private final StationRepository stations;
    private final PriceList prices;
    private final Clock clock;

    public RideService(
            RideRepository rides,
            BikeRepository bikes,
            StationRepository stations,
            PriceList prices,
            Clock clock) {
        this.rides = rides;
        this.bikes = bikes;
        this.stations = stations;
        this.prices = prices;
        this.clock = clock;
    }

    /** A customer can have more than one bike at the same time. */
    public RideView start(String customer, String bikeCode) {
        LocalDateTime now = LocalDateTime.now(clock);
        Bike bike = bikes.findByCode(bikeCode).orElseThrow();
        if (bike.getStation() == null || bike.isBroken()) {
            throw new ConflictException("Bike " + bikeCode + " cannot be taken");
        }
        if (bike.isReserved()) {
            if (!bike.getReservedBy().equals(customer)) {
                throw new ConflictException("Bike " + bikeCode + " is kept for somebody else");
            }
            if (now.isAfter(bike.getReservedUntil())) {
                throw new ConflictException("The reservation is over");
            }
        }
        bike.cancelReservation();
        bike.getStation().bikeLeft();
        bike.setStation(null);
        return RideView.of(rides.save(new Ride(customer, bike, now)));
    }

    public RideView end(String customer, String bikeCode, long stationId) {
        LocalDateTime now = LocalDateTime.now(clock);
        Bike bike = bikes.findByCode(bikeCode).orElseThrow();
        Station station = stations.findById(stationId).orElseThrow();
        if (station.freePlaces() <= 0) {
            throw new ConflictException(station.getName() + " is full");
        }
        Ride ride = rides.findFirstByCustomerAndEndedAtIsNullOrderById(customer)
                .orElseThrow(() -> new ConflictException(customer + " is not riding " + bikeCode));
        bike.setStation(station);
        station.bikeArrived();
        ride.end(now, prices.cents(Duration.between(ride.getStartedAt(), now), isFirstOfTheDay(ride)));
        return RideView.of(ride);
    }

    public List<RideView> ridesOf(String customer) {
        return rides.findByCustomerOrderById(customer).stream().map(RideView::of).toList();
    }

    private boolean isFirstOfTheDay(Ride ride) {
        return rides.findByCustomerOrderById(ride.getCustomer()).stream()
                .noneMatch(other -> other.isOver() && other.day().equals(ride.day()));
    }
}
