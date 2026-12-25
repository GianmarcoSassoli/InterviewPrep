package com.parking.service;

import com.parking.dto.SpotView;
import com.parking.model.Spot;
import com.parking.model.VehicleKind;
import com.parking.repository.SpotRepository;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class SpotService {

    private final SpotRepository spots;

    public SpotService(SpotRepository spots) {
        this.spots = spots;
    }

    public List<SpotView> map() {
        return spots.findAllByOrderByNumberAsc().stream().map(SpotView::of).toList();
    }

    /** The free spot for a vehicle: in its own zone or, when that is full, in the next larger one. */
    public Optional<Spot> freeSpotFor(VehicleKind vehicle) {
        for (VehicleKind zone : EnumSet.range(vehicle, VehicleKind.VAN)) {
            Optional<Spot> closest = spots.findByKindAndTakenFalse(zone).stream()
                    .min(Comparator.comparing(Spot::getNumber));
            if (closest.isPresent()) {
                return closest;
            }
        }
        return Optional.empty();
    }
}
