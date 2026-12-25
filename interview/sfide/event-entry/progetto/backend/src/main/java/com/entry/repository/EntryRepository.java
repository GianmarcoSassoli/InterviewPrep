package com.entry.repository;

import com.entry.model.Entry;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EntryRepository extends JpaRepository<Entry, Long> {

    boolean existsByTicketCode(String ticketCode);

    List<Entry> findByFestivalDayOrderByEnteredAtAscIdAsc(LocalDate festivalDay);
}
