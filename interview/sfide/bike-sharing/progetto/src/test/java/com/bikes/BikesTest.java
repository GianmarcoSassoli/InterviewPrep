package com.bikes;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bikes.model.Bike;
import com.bikes.model.Station;
import com.bikes.repository.BikeRepository;
import com.bikes.repository.RideRepository;
import com.bikes.repository.StationRepository;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Starts the application with two stations of three places, Park and Harbour, and no bikes. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestClock.class)
abstract class BikesTest {

    @Autowired MockMvc api;
    @Autowired TestClock clock;
    @Autowired StationRepository stations;
    @Autowired BikeRepository bikes;
    @Autowired RideRepository rides;

    Station park;
    Station harbour;

    @BeforeEach
    void twoStations() {
        rides.deleteAll();
        bikes.deleteAll();
        stations.deleteAll();
        clock.reset();
        park = stations.save(new Station("Park", 3));
        harbour = stations.save(new Station("Harbour", 3));
    }

    /** New bikes left at a station by the truck. */
    void newBikes(Station station, String... codes) throws Exception {
        for (String code : codes) {
            bikes.save(new Bike(code));
            truckLeaves(code, station).andExpect(status().isOk());
        }
    }

    ResultActions truckLeaves(String code, Station station) throws Exception {
        return api.perform(post("/api/staff/bikes/" + code + "/station?station=" + station.getId()));
    }

    ResultActions reserve(String customer, String code) throws Exception {
        return api.perform(put("/api/bikes/" + code + "/reservation?customer=" + customer));
    }

    ResultActions start(String customer, String code) throws Exception {
        return api.perform(post("/api/bikes/" + code + "/start?customer=" + customer));
    }

    ResultActions end(String customer, String code, Station station) throws Exception {
        return api.perform(post("/api/bikes/" + code + "/end?customer=" + customer
                + "&station=" + station.getId()));
    }

    void waitMinutes(int minutes) {
        clock.advance(Duration.ofMinutes(minutes));
    }

    void expectOnMap(Station station, int bikes, int freePlaces) throws Exception {
        String row = "$[?(@.name == '" + station.getName() + "')]";
        api.perform(get("/api/stations"))
                .andExpect(jsonPath(row + ".bikes").value(bikes))
                .andExpect(jsonPath(row + ".freePlaces").value(freePlaces));
    }
}
