package com.trains.repository;

import com.trains.model.Train;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrainRepository extends JpaRepository<Train, Long> {

    List<Train> findAllByOrderByIdAsc();
}
