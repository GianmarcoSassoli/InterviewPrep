package com.shelter.repository;

import com.shelter.model.Visit;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    boolean existsByPetIdAndDay(Long petId, LocalDate day);

    List<Visit> findAllByOrderByDayAscIdAsc();

    void deleteByPetId(Long petId);
}
