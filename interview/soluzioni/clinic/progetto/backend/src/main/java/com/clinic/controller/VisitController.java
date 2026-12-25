package com.clinic.controller;

import com.clinic.dto.NewVisit;
import com.clinic.dto.VisitView;
import com.clinic.service.VisitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class VisitController {

    private final VisitService visits;

    VisitController(VisitService visits) {
        this.visits = visits;
    }

    @PostMapping("/api/visits")
    @ResponseStatus(HttpStatus.CREATED)
    VisitView book(@Valid @RequestBody NewVisit request) {
        return visits.book(request);
    }
}
