package com.matchmaking.repository;

import com.matchmaking.model.Player;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    boolean existsByName(String name);
}
