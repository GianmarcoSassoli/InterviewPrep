package com.parking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.parking.error.ConflictException;
import com.parking.model.Stay;
import com.parking.model.VehicleKind;
import com.parking.service.StayService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class StayServiceTest extends ParkingTest {

    @Autowired StayService service;

    @Test
    void aVehicleGetsTheFreeSpotClosestToTheEntrance() {
        take("C1");
        take("C3");

        assertThat(service.enter("FT318LM", VehicleKind.CAR, false).spot()).isEqualTo("C2");
        assertThat(isTaken("C2")).isTrue();
    }

    @Test
    void whenTheirZoneIsFullCarsUseTheOneForVans() {
        fill(VehicleKind.CAR);

        assertThat(service.enter("FT318LM", VehicleKind.CAR, false).spot()).isEqualTo("V1");
    }

    @Test
    void aVanNeverUsesTheZoneForCars() {
        fill(VehicleKind.VAN);

        assertThatThrownBy(() -> service.enter("FW640CZ", VehicleKind.VAN, false))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void aVehicleCannotEnterTwice() {
        service.enter("FT318LM", VehicleKind.CAR, false);

        assertThatThrownBy(() -> service.enter("ft 318 lm", VehicleKind.CAR, false))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void leavingFreesTheSpot() {
        Stay stay = parked("FT318LM", "C5", 40);

        service.leave(stay.getId());

        assertThat(isTaken("C5")).isFalse();
        assertThat(service.inside()).isEmpty();
    }

    @Test
    void aVehicleCannotLeaveTwice() {
        Stay stay = parked("FT318LM", "C5", 40);
        service.leave(stay.getId());

        assertThatThrownBy(() -> service.leave(stay.getId())).isInstanceOf(ConflictException.class);
    }
}
