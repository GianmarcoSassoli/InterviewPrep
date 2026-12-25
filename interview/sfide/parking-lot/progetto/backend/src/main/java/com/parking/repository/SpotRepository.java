package com.parking.repository;

import com.parking.model.Spot;
import com.parking.model.VehicleKind;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpotRepository extends JpaRepository<Spot, String> {

    List<Spot> findByKindAndTakenFalse(VehicleKind kind);

    List<Spot> findAllByOrderByNumberAsc();
}
