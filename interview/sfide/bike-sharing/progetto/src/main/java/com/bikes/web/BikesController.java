package com.bikes.web;

import com.bikes.service.ReservationService;
import com.bikes.service.RideService;
import com.bikes.service.RideService.RideView;
import com.bikes.service.StationService;
import com.bikes.service.StationService.StationView;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class BikesController {

    private final StationService stations;
    private final ReservationService reservations;
    private final RideService rides;

    BikesController(StationService stations, ReservationService reservations, RideService rides) {
        this.stations = stations;
        this.reservations = reservations;
        this.rides = rides;
    }

    @GetMapping("/stations")
    List<StationView> map() {
        return stations.map();
    }

    @PutMapping("/bikes/{code}/reservation")
    void reserve(@PathVariable String code, @RequestParam String customer) {
        reservations.reserve(customer, code);
    }

    @DeleteMapping("/bikes/{code}/reservation")
    void cancel(@PathVariable String code, @RequestParam String customer) {
        reservations.cancel(customer, code);
    }

    @PostMapping("/bikes/{code}/start")
    RideView start(@PathVariable String code, @RequestParam String customer) {
        return rides.start(customer, code);
    }

    @PostMapping("/bikes/{code}/end")
    RideView end(
            @PathVariable String code, @RequestParam String customer, @RequestParam long station) {
        return rides.end(customer, code, station);
    }

    @GetMapping("/rides")
    List<RideView> ridesOf(@RequestParam String customer) {
        return rides.ridesOf(customer);
    }

    @PostMapping("/bikes/{code}/broken")
    void broken(@PathVariable String code) {
        stations.reportBroken(code);
    }

    @PostMapping("/staff/bikes/{code}/workshop")
    void takeToWorkshop(@PathVariable String code) {
        stations.takeToWorkshop(code);
    }

    @PostMapping("/staff/bikes/{code}/station")
    void leaveAt(@PathVariable String code, @RequestParam long station) {
        stations.leaveAt(code, station);
    }
}
