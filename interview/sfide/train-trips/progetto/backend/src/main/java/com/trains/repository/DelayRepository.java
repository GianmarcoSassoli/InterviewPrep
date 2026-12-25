package com.trains.repository;

import com.trains.model.Delay;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DelayRepository extends JpaRepository<Delay, Long> {

    /** The delays of a train, from the first one written to the last. */
    List<Delay> findByTrainIdAndDayOrderByIdAsc(Long trainId, LocalDate day);
}
