package com.helpdesk;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;

class Ticket1HiddenTest extends HelpDeskTest {

    private void expectDeadline(String now, boolean urgent, String deadline) throws Exception {
        clock.set(now);
        read(request("Printer", urgent)).andExpect(jsonPath("$.deadline").value(deadline + ":00"));
    }

    @Test
    void theWeekendDoesNotCount() throws Exception {
        expectDeadline("2026-03-13T15:00", true, "2026-03-16T11:00");
        expectDeadline("2026-03-13T18:00", true, "2026-03-16T13:00");
        expectDeadline("2026-03-12T15:00", false, "2026-03-16T15:00");
    }

    @Test
    void aRequestOfSaturdayStartsOnMonday() throws Exception {
        expectDeadline("2026-03-14T11:00", true, "2026-03-16T13:00");
        expectDeadline("2026-03-15T23:00", true, "2026-03-16T13:00");
    }

    @Test
    void beforeNineTheOfficeIsClosed() throws Exception {
        expectDeadline("2026-03-10T07:30", true, "2026-03-10T13:00");
        expectDeadline("2026-03-10T00:10", false, "2026-03-11T17:00");
    }
}
