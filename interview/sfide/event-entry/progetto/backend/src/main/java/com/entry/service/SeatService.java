package com.entry.service;

import com.entry.dto.NewGroup;
import com.entry.dto.SeatView;
import com.entry.error.ConflictException;
import com.entry.model.Seat;
import com.entry.repository.SeatRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeatService {

    private final SeatRepository seats;
    private final SeatFinder finder;

    SeatService(SeatRepository seats, SeatFinder finder) {
        this.seats = seats;
        this.finder = finder;
    }

    public List<SeatView> all() {
        return seats.findAllByOrderByRowAscNumberAsc().stream().map(Views::of).toList();
    }

    @Transactional
    public List<SeatView> seat(NewGroup group) {
        if (group.people() < 1) {
            throw new IllegalArgumentException("A group has at least one person");
        }
        List<Seat> found = finder.together(seats.findByTakenByIsNullOrderByRowAscNumberAsc(), group.people());
        if (found.isEmpty()) {
            throw new ConflictException("There are not " + group.people() + " free seats together");
        }
        found.forEach(seat -> seat.setTakenBy(group.name()));
        return found.stream().map(Views::of).toList();
    }
}
