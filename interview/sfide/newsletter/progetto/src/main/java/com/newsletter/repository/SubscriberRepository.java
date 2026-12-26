package com.newsletter.repository;

import com.newsletter.model.Subscriber;
import com.newsletter.model.Subscriber.State;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriberRepository extends JpaRepository<Subscriber, Long> {

    boolean existsByEmailAndState(String email, State state);

    Optional<Subscriber> findByToken(String token);

    List<Subscriber> findByStateNot(State state);

    long countByState(State state);
}
