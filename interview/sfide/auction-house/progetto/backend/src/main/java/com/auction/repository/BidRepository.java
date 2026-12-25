package com.auction.repository;

import com.auction.model.Bid;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BidRepository extends JpaRepository<Bid, Long> {

    /** The offers for a lot, the newest first. */
    List<Bid> findByLotIdOrderByPlacedAtDescIdDesc(Long lotId);
}
