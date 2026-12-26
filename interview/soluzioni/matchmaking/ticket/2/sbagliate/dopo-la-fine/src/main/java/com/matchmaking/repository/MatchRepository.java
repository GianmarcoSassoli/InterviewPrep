package com.matchmaking.repository;

import com.matchmaking.model.Match;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MatchRepository extends JpaRepository<Match, Long> {

    @Query("""
            select m from Match m
            where m.winner is null and (m.playerOne.id = :playerId or m.playerTwo.id = :playerId)
            order by m.id
            """)
    List<Match> findBeingPlayedBy(long playerId);

    boolean existsByPlayerOneIdOrPlayerTwoId(long one, long two);

    long countByWinnerId(long playerId);
}
