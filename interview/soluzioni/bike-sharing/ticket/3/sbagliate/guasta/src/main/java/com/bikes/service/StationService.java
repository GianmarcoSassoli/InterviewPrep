package com.bikes.service;

import com.bikes.model.Bike;
import com.bikes.model.Station;
import com.bikes.repository.BikeRepository;
import com.bikes.repository.StationRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The map of the stations, and the work of the staff. */
@Service
@Transactional
public class StationService {

    /** @param bikes how many can be taken now */
    public record StationView(long id, String name, long bikes, int freePlaces) {}

    private final StationRepository stations;
    private final BikeRepository bikes;
    private final Clock clock;

    public StationService(StationRepository stations, BikeRepository bikes, Clock clock) {
        this.stations = stations;
        this.bikes = bikes;
        this.clock = clock;
    }

    public List<StationView> map() {
        return stations.findAll().stream().map(this::view).toList();
    }

    /** The bike stays where it is until the staff takes it away. */
    public void reportBroken(String bikeCode) {
        Bike bike = parkedBike(bikeCode);
        bike.setBroken(true);
        bike.getStation().bikeLeft();
    }

    /** The truck takes a bike to the workshop. */
    public void takeToWorkshop(String bikeCode) {
        Bike bike = parkedBike(bikeCode);
        if (!bike.isBroken()) {
            bike.getStation().bikeLeft();
        }
        bike.cancelReservation();
        bike.setStation(null);
    }

    /** The truck leaves a bike at a station, taken from another one or repaired. */
    public void leaveAt(String bikeCode, long stationId) {
        Bike bike = bikes.findByCode(bikeCode).orElseThrow();
        Station station = stations.findById(stationId).orElseThrow();
        if (station.freePlaces() <= 0) {
            throw new ConflictException(station.getName() + " is full");
        }
        bike.cancelReservation();
        if (bike.getStation() != null) {
            bike.getStation().bikeLeft();
        }
        bike.setBroken(false);
        bike.setStation(station);
        station.bikeArrived();
    }

    private Bike parkedBike(String bikeCode) {
        Bike bike = bikes.findByCode(bikeCode).orElseThrow();
        if (bike.getStation() == null) {
            throw new ConflictException("Bike " + bikeCode + " is not at a station");
        }
        return bike;
    }

    private StationView view(Station station) {
        LocalDateTime now = LocalDateTime.now(clock);
        List<Bike> here = bikes.findByStationId(station.getId());
        return new StationView(
                station.getId(),
                station.getName(),
                here.stream().filter(bike -> bike.isAvailable(now)).count(),
                station.freePlaces());
    }
}
