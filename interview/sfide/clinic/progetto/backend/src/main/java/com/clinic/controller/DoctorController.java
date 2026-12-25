package com.clinic.controller;

import com.clinic.dto.DoctorView;
import com.clinic.dto.VisitView;
import com.clinic.service.VisitService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/doctors")
class DoctorController {

    private final VisitService visits;

    DoctorController(VisitService visits) {
        this.visits = visits;
    }

    @GetMapping
    List<DoctorView> doctors() {
        return visits.doctors();
    }

    @GetMapping("/{id}/days/{day}")
    List<VisitView> day(@PathVariable Long id, @PathVariable LocalDate day) {
        return visits.day(id, day);
    }

    @DeleteMapping("/{id}/days/{day}")
    List<VisitView> away(@PathVariable Long id, @PathVariable LocalDate day) {
        return visits.away(id, day);
    }

    @GetMapping("/{id}/days/{day}/times")
    List<LocalTime> times(
            @PathVariable Long id,
            @PathVariable LocalDate day,
            @RequestParam int minutes,
            @RequestParam boolean urgent) {
        return visits.startTimes(id, day, minutes, urgent);
    }
}
