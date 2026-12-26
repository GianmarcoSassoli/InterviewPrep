package com.matchmaking.repository;

import com.matchmaking.model.LobbyEntry;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LobbyRepository extends JpaRepository<LobbyEntry, Long> {

    Optional<LobbyEntry> findFirstByPlayerId(long playerId);

    List<LobbyEntry> findAllByOrderBySinceAscIdAsc();
}
