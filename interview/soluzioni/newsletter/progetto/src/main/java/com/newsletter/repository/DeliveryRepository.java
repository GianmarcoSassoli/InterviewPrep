package com.newsletter.repository;

import com.newsletter.model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    boolean existsByIssueIdAndSubscriberId(long issueId, long subscriberId);

    long countByIssueId(long issueId);
}
