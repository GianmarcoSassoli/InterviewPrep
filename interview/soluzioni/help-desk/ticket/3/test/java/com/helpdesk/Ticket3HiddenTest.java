package com.helpdesk;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class Ticket3HiddenTest extends HelpDeskTest {

    @Test
    void anAnswerOpensAClosedRequestAgain() throws Exception {
        long printer = request("Printer", true);
        clock.set("2026-03-10T11:00");
        tell(printer, "close");
        clock.set("2026-03-12T10:00");
        tell(printer, "answer")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(printer))
                .andExpect(jsonPath("$.state").value("OPEN"))
                .andExpect(jsonPath("$.deadline").value("2026-03-12T14:00:00"));
        requestsOf("Nora").andExpect(jsonPath("$[*].subject", contains("Printer")));
    }

    @Test
    void afterTwoWeeksItIsANewRequest() throws Exception {
        long printer = request("Printer", true);
        tell(printer, "close");
        clock.set("2026-04-01T10:00");
        tell(printer, "answer")
                .andExpect(jsonPath("$.id").value(not((int) printer)))
                .andExpect(jsonPath("$.subject").value("Printer"))
                .andExpect(jsonPath("$.state").value("OPEN"));
        read(printer).andExpect(jsonPath("$.state").value("CLOSED"));
        read(printer + "/messages").andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void whoGoesAwayLeavesTheRequestsToTheOthers() throws Exception {
        request("One", true);
        request("Two", true);
        request("Three", true);
        colleague("Omar");
        colleague("Rita");
        request("Four", true);
        away("Nora", true).andExpect(status().isOk());
        requestsOf("Nora").andExpect(jsonPath("$.length()").value(0));
        requestsOf("Omar").andExpect(jsonPath("$.length()").value(2));
        requestsOf("Rita").andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void aRequestDoesNotGoBackToWhoIsAway() throws Exception {
        long printer = request("Printer", true);
        tell(printer, "close");
        colleague("Omar");
        away("Nora", true);
        tell(printer, "answer").andExpect(jsonPath("$.colleague").value("Omar"));
    }
}
