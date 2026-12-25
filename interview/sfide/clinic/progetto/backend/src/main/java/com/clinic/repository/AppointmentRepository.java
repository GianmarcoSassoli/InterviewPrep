package com.clinic.repository;

import com.clinic.model.Appointment;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByStartBeforeOrderByStartAsc(LocalDateTime time);
}
