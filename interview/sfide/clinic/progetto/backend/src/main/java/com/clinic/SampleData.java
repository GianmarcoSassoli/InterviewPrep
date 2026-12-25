package com.clinic;

import com.clinic.model.Appointment;
import com.clinic.model.Doctor;
import com.clinic.repository.DoctorRepository;
import com.clinic.service.PriceList;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("clinic.sample-data")
class SampleData implements CommandLineRunner {

    private final DoctorRepository doctors;
    private final PriceList prices;

    SampleData(DoctorRepository doctors, PriceList prices) {
        this.doctors = doctors;
        this.prices = prices;
    }

    @Override
    public void run(String... args) {
        Doctor riva = new Doctor("Dr. Riva", LocalTime.of(9, 0), LocalTime.of(13, 0));
        Doctor conti = new Doctor("Dr. Conti", LocalTime.of(14, 0), LocalTime.of(18, 0));

        visit(riva, -1, "09:00", 60, false, "Anna Costa", "555 0147").pay(new BigDecimal("120"));
        visit(riva, -1, "10:00", 30, false, "Paul Berg", "555 0162").pay(new BigDecimal("20"));
        visit(conti, -1, "15:00", 45, true, "Ines Duarte", "555 0118");
        visit(riva, 1, "09:00", 60, false, "Karl Vogt", "555 0193");
        visit(riva, 1, "09:15", 15, true, "Mia Lund", "555 0125");
        visit(riva, 1, "11:00", 30, false, "Omar Haddad", "555 0171");
        visit(riva, 1, "12:00", 30, false, "Rosa Marin", "555 0139");
        visit(conti, 1, "14:30", 60, false, "Emil Novak", "555 0184");
        visit(conti, 2, "16:00", 30, false, "Lena Fischer", "555 0156");

        doctors.save(riva);
        doctors.save(conti);
    }

    private Appointment visit(
            Doctor doctor, int day, String time, int minutes, boolean urgent, String patient, String phone) {
        Appointment appointment = new Appointment(
                doctor,
                LocalDate.now().plusDays(day).atTime(LocalTime.parse(time)),
                minutes,
                urgent,
                patient,
                phone,
                prices.priceOf(minutes, urgent));
        doctor.getAppointments().add(appointment);
        return appointment;
    }
}
