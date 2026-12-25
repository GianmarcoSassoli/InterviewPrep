package com.expenses.controller;

import com.expenses.dto.NewExpense;
import com.expenses.dto.Transfer;
import com.expenses.dto.TripName;
import com.expenses.dto.TripView;
import com.expenses.service.TripService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trips")
class TripController {

    private final TripService trips;

    TripController(TripService trips) {
        this.trips = trips;
    }

    @GetMapping
    List<TripName> all() {
        return trips.all();
    }

    @GetMapping("/{id}")
    TripView view(@PathVariable int id) {
        return trips.view(id);
    }

    @PostMapping("/{id}/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    void addExpense(@PathVariable int id, @RequestBody NewExpense expense) {
        trips.addExpense(id, expense);
    }

    @PostMapping("/{id}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    void pay(@PathVariable int id, @RequestBody Transfer transfer) {
        trips.pay(id, transfer);
    }

    @DeleteMapping("/{id}/members/{personId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void leave(@PathVariable int id, @PathVariable int personId) {
        trips.leave(id, personId);
    }
}
