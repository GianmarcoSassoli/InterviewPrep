package com.clinic.service;

import com.clinic.dto.BillView;
import com.clinic.error.ConflictException;
import com.clinic.error.NotFoundException;
import com.clinic.model.Appointment;
import com.clinic.repository.AppointmentRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BillService {

    private static final Logger log = LoggerFactory.getLogger(BillService.class);

    private final AppointmentRepository appointments;

    public BillService(AppointmentRepository appointments) {
        this.appointments = appointments;
    }

    /** The visits already made that are not paid yet, oldest first. */
    public List<BillView> toPay() {
        return appointments.findByStartBeforeOrderByStartAsc(LocalDateTime.now()).stream()
                .filter(visit -> !visit.isPaid())
                .map(BillView::of)
                .toList();
    }

    public BillView pay(Long visitId, BigDecimal amount) {
        Appointment visit = appointments.findById(visitId)
                .orElseThrow(() -> new NotFoundException("Visit", visitId));
        if (amount.compareTo(visit.due()) > 0) {
            throw new ConflictException(visit.getPatient() + " has only " + visit.due() + " to pay");
        }

        visit.pay(amount);
        log.info("{} paid {}, {} left", visit.getPatient(), amount, visit.due());
        return BillView.of(visit);
    }
}
