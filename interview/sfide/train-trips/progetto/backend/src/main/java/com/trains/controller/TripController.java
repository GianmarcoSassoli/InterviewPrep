package com.trains.controller;

import com.trains.dto.DirectTrain;
import com.trains.dto.TrainView;
import com.trains.dto.TripView;
import com.trains.service.TripService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class TripController {

    private final TripService trips;

    TripController(TripService trips) {
        this.trips = trips;
    }

    @GetMapping("/trains")
    List<TrainView> trains() {
        return trips.trains();
    }

    @GetMapping("/trip")
    TripView search(@RequestParam String from, @RequestParam String to, @RequestParam LocalDateTime at) {
        return trips.search(from, to, at);
    }

    @GetMapping("/direct-trains")
    List<DirectTrain> direct(@RequestParam String from, @RequestParam String to, @RequestParam LocalDate day) {
        return trips.direct(from, to, day);
    }
}
