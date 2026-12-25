package com.clinic.service;

import com.clinic.dto.DoctorView;
import com.clinic.dto.NewVisit;
import com.clinic.dto.VisitView;
import com.clinic.error.ConflictException;
import com.clinic.error.NotFoundException;
import com.clinic.model.Appointment;
import com.clinic.model.Doctor;
import com.clinic.repository.AppointmentRepository;
import com.clinic.repository.DoctorRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class VisitService {

    private static final Logger log = LoggerFactory.getLogger(VisitService.class);

    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final ScheduleService schedule;
    private final PriceList prices;

    public VisitService(
            DoctorRepository doctors,
            AppointmentRepository appointments,
            ScheduleService schedule,
            PriceList prices) {
        this.doctors = doctors;
        this.appointments = appointments;
        this.schedule = schedule;
        this.prices = prices;
    }

    public List<DoctorView> doctors() {
        return doctors.findAll().stream().map(DoctorView::of).toList();
    }

    public List<VisitView> day(Long doctorId, LocalDate day) {
        return doctor(doctorId).visitsOn(day).stream().map(VisitView::of).toList();
    }

    public List<LocalTime> startTimes(Long doctorId, LocalDate day, int minutes, boolean urgent) {
        return schedule.startTimes(doctor(doctorId), day, minutes, urgent);
    }

    public VisitView book(NewVisit request) {
        Doctor doctor = doctor(request.doctorId());
        List<LocalTime> times =
                schedule.startTimes(doctor, request.day(), request.minutes(), request.urgent());
        if (!times.contains(request.time())) {
            throw new ConflictException(doctor.getName() + " is not free at " + request.time());
        }

        Appointment visit = appointments.save(new Appointment(
                doctor,
                request.day().atTime(request.time()),
                request.minutes(),
                request.urgent(),
                request.patient(),
                request.phone(),
                prices.priceOf(request.minutes(), request.urgent())));
        log.info("{} visits {} on {}", doctor.getName(), visit.getPatient(), visit.getStart());
        return VisitView.of(visit);
    }

    /** The doctor is not coming: the visits of the day are deleted, and the answer says who to call. */
    public List<VisitView> away(Long doctorId, LocalDate day) {
        Doctor doctor = doctor(doctorId);
        List<Appointment> removed = doctor.clear(day);
        log.info("{} is away on {}: {} visits deleted", doctor.getName(), day, removed.size());
        return removed.stream().map(VisitView::of).toList();
    }

    private Doctor doctor(Long doctorId) {
        return doctors.findById(doctorId).orElseThrow(() -> new NotFoundException("Doctor", doctorId));
    }
}
