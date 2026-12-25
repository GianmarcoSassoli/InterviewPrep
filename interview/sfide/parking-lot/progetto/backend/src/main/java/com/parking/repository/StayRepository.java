package com.parking.repository;

import com.parking.model.Stay;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StayRepository extends JpaRepository<Stay, Long> {

    List<Stay> findByLeftAtIsNullOrderByEnteredAtAsc();

    boolean existsByPlateAndLeftAtIsNull(String plate);
}
