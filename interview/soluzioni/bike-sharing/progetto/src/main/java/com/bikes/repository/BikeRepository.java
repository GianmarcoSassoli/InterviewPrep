package com.bikes.repository;

import com.bikes.model.Bike;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BikeRepository extends JpaRepository<Bike, Long> {

    Optional<Bike> findByCode(String code);

    List<Bike> findByStationId(long stationId);

    List<Bike> findByReservedBy(String customer);
}
