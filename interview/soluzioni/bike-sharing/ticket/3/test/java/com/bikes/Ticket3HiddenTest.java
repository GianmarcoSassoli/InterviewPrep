package com.bikes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class Ticket3HiddenTest extends BikesTest {

    private void broken(String code) throws Exception {
        api.perform(post("/api/bikes/" + code + "/broken")).andExpect(status().isOk());
    }

    private void toWorkshop(String code) throws Exception {
        api.perform(post("/api/staff/bikes/" + code + "/workshop")).andExpect(status().isOk());
    }

    @Test
    void theTruckFreesThePlaceItTakesFrom() throws Exception {
        newBikes(park, "B1", "B2", "B3");
        truckLeaves("B1", harbour).andExpect(status().isOk());
        expectOnMap(park, 2, 1);
        expectOnMap(harbour, 1, 2);
        start("Ada", "B1");
        end("Ada", "B1", park).andExpect(status().isOk());
        expectOnMap(park, 3, 0);
    }

    @Test
    void aBrokenBikeTakesAPlaceUntilItGoesAway() throws Exception {
        newBikes(park, "B1", "B2", "B3");
        newBikes(harbour, "B4");
        broken("B1");
        expectOnMap(park, 2, 0);
        start("Ada", "B4");
        end("Ada", "B4", park).andExpect(status().isConflict());
        toWorkshop("B1");
        expectOnMap(park, 2, 1);
        end("Ada", "B4", park).andExpect(status().isOk());
        expectOnMap(park, 3, 0);
    }

    @Test
    void theWorkshopCanTakeAnyBikeAndBringItBack() throws Exception {
        newBikes(park, "B1", "B2");
        toWorkshop("B1");
        expectOnMap(park, 1, 2);
        truckLeaves("B1", harbour).andExpect(status().isOk());
        expectOnMap(harbour, 1, 2);
        expectOnMap(park, 1, 2);
        broken("B2");
        toWorkshop("B2");
        truckLeaves("B2", park).andExpect(status().isOk());
        expectOnMap(park, 1, 2);
    }

    @Test
    void aReservedBikeStillTakesItsPlace() throws Exception {
        newBikes(park, "B1", "B2");
        reserve("Ada", "B1");
        expectOnMap(park, 1, 1);
    }
}
