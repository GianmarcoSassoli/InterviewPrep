package com.entry.repository;

import com.entry.model.Ticket;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    Optional<Ticket> findByCode(String code);

    List<Ticket> findByValidOnOrderByHolderAscIdAsc(LocalDate day);
}
