package com.trains.repository;

import com.trains.model.Ticket;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findAllByOrderByIdDesc();

    List<Ticket> findByTrainIdAndDay(Long trainId, LocalDate day);
}
