package com.matchmaking.repository;

import com.matchmaking.model.Player;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    boolean existsByName(String name);

    List<Player> findAllByOrderByRatingDescNameAsc(Pageable page);

    long countByRatingGreaterThan(int rating);
}
