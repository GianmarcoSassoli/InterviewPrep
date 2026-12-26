package com.helpdesk.repository;

import com.helpdesk.model.Request;
import com.helpdesk.model.Request.State;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequestRepository extends JpaRepository<Request, Long> {

    List<Request> findByColleagueNameAndStateNotOrderByDeadline(String colleague, State state);

    List<Request> findByStateNotAndDeadlineBeforeOrderByDeadline(State state, LocalDateTime now);
}
