package com.helpdesk;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;

class Ticket2HiddenTest extends HelpDeskTest {

    private void at(String time, long request, String what) throws Exception {
        clock.set("2026-03-" + time);
        tell(request, what);
    }

    private void expectDeadline(long request, String deadline) throws Exception {
        read(request).andExpect(jsonPath("$.deadline").value("2026-03-" + deadline + ":00"));
    }

    @Test
    void theTimeOfTheCustomerIsNotOurs() throws Exception {
        long printer = request("Printer", true);
        at("10T11:00", printer, "ask");
        at("10T13:00", printer, "answer");
        expectDeadline(printer, "10T16:00");
    }

    @Test
    void theNightInBetweenDoesNotGiveUsMoreTime() throws Exception {
        long printer = request("Printer", true);
        at("10T12:00", printer, "ask");
        at("11T10:00", printer, "answer");
        expectDeadline(printer, "11T12:00");
        at("11T11:00", printer, "ask");
        at("11T16:30", printer, "answer");
        expectDeadline(printer, "12T09:30");
    }

    @Test
    void whileTheCustomerThinksWeAreNotLate() throws Exception {
        long printer = request("Printer", true);
        request("Screen", true);
        at("10T11:00", printer, "ask");
        clock.set("2026-03-11T16:00");
        read("late").andExpect(jsonPath("$[*].subject", contains("Screen")));
        tell(printer, "answer");
        read("late").andExpect(jsonPath("$[*].subject", contains("Screen")));
    }

    @Test
    void askingAgainChangesNothing() throws Exception {
        long printer = request("Printer", true);
        at("10T11:00", printer, "ask");
        at("10T13:00", printer, "ask");
        at("10T14:00", printer, "answer");
        expectDeadline(printer, "10T17:00");
    }
}
