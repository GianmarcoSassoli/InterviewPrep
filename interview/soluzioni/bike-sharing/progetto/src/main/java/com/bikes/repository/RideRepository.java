package com.bikes.repository;

import com.bikes.model.Ride;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RideRepository extends JpaRepository<Ride, Long> {

    List<Ride> findByCustomerOrderById(String customer);

    Optional<Ride> findFirstByCustomerAndBikeCodeAndEndedAtIsNull(String customer, String bikeCode);
}
