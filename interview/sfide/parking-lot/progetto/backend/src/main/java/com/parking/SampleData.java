package com.parking;

import com.parking.model.Spot;
import com.parking.model.Stay;
import com.parking.model.VehicleKind;
import com.parking.repository.SpotRepository;
import com.parking.repository.StayRepository;
import java.time.Duration;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("parking.sample-data")
class SampleData implements CommandLineRunner {

    private final SpotRepository spots;
    private final StayRepository stays;

    SampleData(SpotRepository spots, StayRepository stays) {
        this.spots = spots;
        this.stays = stays;
    }

    @Override
    public void run(String... args) {
        createSpots("M", VehicleKind.MOTORBIKE, 4);
        createSpots("C", VehicleKind.CAR, 12);
        createSpots("V", VehicleKind.VAN, 4);

        park("M1", "DK44172", VehicleKind.MOTORBIKE, false, 6);
        park("C1", "FT318LM", VehicleKind.CAR, false, 80);
        park("C3", "GA902RS", VehicleKind.CAR, true, 230);
        park("C4", "EX557BN", VehicleKind.CAR, false, 26 * 60 + 35);
        park("V1", "FW640CZ", VehicleKind.VAN, false, 185);
    }

    private void createSpots(String zone, VehicleKind kind, int howMany) {
        for (int number = 1; number <= howMany; number++) {
            spots.save(new Spot(zone + number, kind, number));
        }
    }

    private void park(String code, String plate, VehicleKind kind, boolean resident, int minutesAgo) {
        Spot spot = spots.findById(code).orElseThrow();
        spot.setTaken(true);
        spots.save(spot);
        Instant enteredAt = Instant.now().minus(Duration.ofMinutes(minutesAgo));
        stays.save(new Stay(plate, kind, resident, spot, enteredAt));
    }
}
