package com.guesthouse;

import static org.assertj.core.api.Assertions.assertThat;

import com.guesthouse.dto.Offer;
import com.guesthouse.model.Room;
import com.guesthouse.service.AvailabilityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class AvailabilityServiceTest extends GuesthouseTest {

    @Autowired AvailabilityService availability;

    @BeforeEach
    void moreRooms() {
        rooms.save(new Room("Terrace", 4, 12000));
        rooms.save(new Room("Lake", 3, 9000));
        rooms.save(new Room("Tower", 2, 8500));
        rooms.save(new Room("Attic", 2, 5500));
    }

    @Test
    void theOffersAreTheThreeCheapestRooms() {
        assertThat(availability.offers(march(1, 3), 2))
                .extracting(Offer::room)
                .containsExactly("Attic", "Garden", "Tower");
    }

    @Test
    void aSmallRoomIsNeverOffered() {
        assertThat(availability.offers(march(1, 3), 3))
                .extracting(Offer::room)
                .containsExactly("Lake", "Terrace");
    }

    @Test
    void aTakenRoomIsNeverOffered() {
        book(garden, march(2, 5));

        assertThat(availability.offers(march(1, 3), 2)).extracting(Offer::room).doesNotContain("Garden");
    }
}
