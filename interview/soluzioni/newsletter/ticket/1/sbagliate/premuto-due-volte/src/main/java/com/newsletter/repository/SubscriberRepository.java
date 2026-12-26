package com.newsletter.repository;

import com.newsletter.model.Subscriber;
import com.newsletter.model.Subscriber.State;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriberRepository extends JpaRepository<Subscriber, Long> {

    Optional<Subscriber> findFirstByEmailAndStateNot(String email, State state);

    Optional<Subscriber> findByToken(String token);

    List<Subscriber> findByState(State state);

    long countByState(State state);
}
