package com.helpdesk.repository;

import com.helpdesk.model.Colleague;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColleagueRepository extends JpaRepository<Colleague, String> {

    List<Colleague> findByAwayFalseOrderByName();
}
