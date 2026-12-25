package com.rooms;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class RoomsApiTest extends RoomsTest {

    @Autowired MockMvc api;

    @Test
    void theDayShowsTheTimesOfTheOffice() throws Exception {
        book("Budget", MONDAY, "10:00", "11:00");

        api.perform(get("/api/days/" + MONDAY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rooms[0].meetings[0].title").value("Budget"))
                .andExpect(jsonPath("$.rooms[0].meetings[0].from").value("10:00:00"))
                .andExpect(jsonPath("$.roomsNeeded").value(1));
    }

    @Test
    void aTakenRoomAnswersConflict() throws Exception {
        book("Budget", MONDAY, "10:00", "11:00");
        String body = """
                {"roomId": %d, "title": "Interview", "organiser": "Leo", "people": 3,
                 "day": "%s", "from": "10:00", "to": "10:30", "weeks": 1}
                """.formatted(birch.getId(), MONDAY);

        api.perform(post("/api/meetings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void anUnknownMeetingIsNotFound() throws Exception {
        api.perform(delete("/api/meetings/999999")).andExpect(status().isNotFound());
    }
}
