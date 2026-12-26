package com.helpdesk;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;

class DeadlineTest extends HelpDeskTest {

    @Test
    void anUrgentRequestHasFourHours() throws Exception {
        read(request("Printer", true))
                .andExpect(jsonPath("$.deadline").value("2026-03-10T14:00:00"))
                .andExpect(jsonPath("$.state").value("OPEN"));
    }

    @Test
    void theOfficeClosesInTheEvening() throws Exception {
        clock.set("2026-03-10T15:00");
        read(request("Printer", true)).andExpect(jsonPath("$.deadline").value("2026-03-11T11:00:00"));

        clock.set("2026-03-10T21:30");
        read(request("Screen", true)).andExpect(jsonPath("$.deadline").value("2026-03-11T13:00:00"));
    }

    @Test
    void aNormalRequestHasTwoDays() throws Exception {
        read(request("Printer", false)).andExpect(jsonPath("$.deadline").value("2026-03-12T10:00:00"));
    }

    @Test
    void lateRequestsAreShown() throws Exception {
        request("Printer", true);
        clock.set("2026-03-10T11:00");
        long screen = request("Screen", true);
        request("Phone", false);
        clock.set("2026-03-10T15:30");
        read("late").andExpect(jsonPath("$[*].subject", contains("Printer", "Screen")));

        tell(screen, "close");
        read("late").andExpect(jsonPath("$[*].subject", contains("Printer")));
    }
}
