package com.league.repository;

import com.league.model.Match;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MatchRepository extends JpaRepository<Match, Long> {

    List<Match> findAllByOrderByDayAscIdAsc();

    List<Match> findByDay(LocalDate day);

    List<Match> findByHomeGoalsNotNullOrderByDayAscIdAsc();
}
