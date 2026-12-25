package com.parking;

import com.parking.model.Spot;
import com.parking.model.Stay;
import com.parking.model.VehicleKind;
import com.parking.repository.SpotRepository;
import com.parking.repository.StayRepository;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with an empty car park: 2 spots for motorbikes, 12 for cars, 2 for vans. */
@SpringBootTest(properties = "parking.sample-data=false")
abstract class ParkingTest {

    @Autowired SpotRepository spots;
    @Autowired StayRepository stays;

    @BeforeEach
    void emptyCarPark() {
        stays.deleteAll();
        spots.deleteAll();
        createSpots("M", VehicleKind.MOTORBIKE, 2);
        createSpots("C", VehicleKind.CAR, 12);
        createSpots("V", VehicleKind.VAN, 2);
    }

    private void createSpots(String zone, VehicleKind kind, int howMany) {
        for (int number = 1; number <= howMany; number++) {
            spots.save(new Spot(zone + number, kind, number));
        }
    }

    void fill(VehicleKind zone) {
        for (Spot spot : spots.findByKindAndTakenFalse(zone)) {
            take(spot.getCode());
        }
    }

    Spot take(String code) {
        Spot spot = spots.findById(code).orElseThrow();
        spot.setTaken(true);
        return spots.save(spot);
    }

    Stay parked(String plate, String code, int minutesAgo) {
        Spot spot = take(code);
        Instant enteredAt = Instant.now().minus(Duration.ofMinutes(minutesAgo));
        return stays.save(new Stay(plate, spot.getKind(), false, spot, enteredAt));
    }

    boolean isTaken(String code) {
        return spots.findById(code).orElseThrow().isTaken();
    }
}
