package com.entry.repository;

import com.entry.model.Seat;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findAllByOrderByRowAscNumberAsc();

    List<Seat> findByTakenByIsNullOrderByRowAscNumberAsc();
}
