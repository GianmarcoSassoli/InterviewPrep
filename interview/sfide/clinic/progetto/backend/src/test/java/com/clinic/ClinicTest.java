package com.clinic;

import com.clinic.dto.NewVisit;
import com.clinic.dto.VisitView;
import com.clinic.model.Doctor;
import com.clinic.repository.DoctorRepository;
import com.clinic.service.VisitService;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with one doctor, from 9 to 13, and no visits. */
@SpringBootTest(properties = "clinic.sample-data=false")
abstract class ClinicTest {

    static final LocalDate TOMORROW = LocalDate.now().plusDays(1);
    static final LocalDate YESTERDAY = LocalDate.now().minusDays(1);

    @Autowired DoctorRepository doctors;
    @Autowired VisitService visits;

    Doctor riva;

    @BeforeEach
    void oneDoctor() {
        doctors.deleteAll();
        riva = doctors.save(new Doctor("Dr. Riva", LocalTime.of(9, 0), LocalTime.of(13, 0)));
    }

    VisitView book(LocalDate day, String time, int minutes) {
        return visits.book(visit(day, time, minutes, false));
    }

    VisitView bookUrgent(LocalDate day, String time, int minutes) {
        return visits.book(visit(day, time, minutes, true));
    }

    private NewVisit visit(LocalDate day, String time, int minutes, boolean urgent) {
        LocalTime start = LocalTime.parse(time);
        return new NewVisit(riva.getId(), day, start, minutes, urgent, "Anna Costa", "555 0147");
    }
}
