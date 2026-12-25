package com.auction.repository;

import com.auction.model.Lot;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LotRepository extends JpaRepository<Lot, Long> {

    List<Lot> findAllByOrderByEndsAtAscIdAsc();

    List<Lot> findByClosedFalseAndEndsAtLessThanEqualOrderByEndsAtAsc(Instant moment);
}
