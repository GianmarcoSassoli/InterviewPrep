package com.helpdesk;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class RequestTest extends HelpDeskTest {

    @Test
    void theCustomerAndTheColleagueWriteToEachOther() throws Exception {
        long printer = request("Printer", true);
        tell(printer, "ask").andExpect(jsonPath("$.state").value("ASKED"));
        tell(printer, "answer").andExpect(jsonPath("$.state").value("OPEN"));

        read(printer + "/messages").andExpect(jsonPath("$[*].author", contains("Ada", "Nora", "Ada")));
    }

    @Test
    void aClosedRequestIsOver() throws Exception {
        long printer = request("Printer", true);
        tell(printer, "close").andExpect(jsonPath("$.state").value("CLOSED"));

        tell(printer, "ask").andExpect(status().isConflict());
        requestsOf("Nora").andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void whoHasFewerRequestsGetsTheNextOne() throws Exception {
        colleague("Omar");
        request("One", true);
        request("Two", true);
        request("Three", true);

        requestsOf("Nora").andExpect(jsonPath("$[*].subject", contains("One", "Three")));
        requestsOf("Omar").andExpect(jsonPath("$[*].subject", contains("Two")));
    }

    @Test
    void whoIsAwayGetsNoNewRequests() throws Exception {
        colleague("Omar");
        away("Nora", true).andExpect(status().isOk());
        request("One", true);
        request("Two", true);

        requestsOf("Omar").andExpect(jsonPath("$.length()").value(2));
    }
}
