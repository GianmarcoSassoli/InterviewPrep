package com.guesthouse.repository;

import com.guesthouse.model.Booking;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByRoomIdAndCancelledFalse(Long roomId);

    List<Booking> findByCancelledFalseAndDepartureGreaterThanEqualOrderByArrivalAsc(LocalDate day);
}
