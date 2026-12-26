package com.warehouse;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket4HiddenTest extends WarehouseTest {

    private long pasta;

    @BeforeEach
    void fiftyBoxes() throws Exception {
        pasta = arrive("pasta", "B1", 50, null);
        waitMinutes(90);
    }

    private void expectFree(int boxes) throws Exception {
        read("products/pasta/available").andExpect(content().string(String.valueOf(boxes)));
    }

    @Test
    void whatHasLeftInTheMeantimeStaysAway() throws Exception {
        order("pasta", 5);
        waitMinutes(30);
        count(pasta, 48, "11:00").andExpect(status().isOk());
        expectFree(43);
        order("pasta", 3);
        expectFree(40);
    }

    @Test
    void whatLeftBeforeTheCountIsAlreadyInIt() throws Exception {
        order("pasta", 5);
        waitMinutes(30);
        count(pasta, 44, "11:45").andExpect(status().isOk());
        expectFree(44);
    }

    @Test
    void anOlderCountDoesNotCancelANewerOne() throws Exception {
        waitMinutes(30);
        count(pasta, 48, "11:45").andExpect(status().isOk());
        count(pasta, 30, "11:00").andExpect(status().isConflict());
        expectFree(48);
    }

    @Test
    void aSecondCountFindsTheFirstOne() throws Exception {
        waitMinutes(30);
        count(pasta, 48, "11:00");
        waitMinutes(10);
        count(pasta, 48, "11:30").andExpect(status().isOk());
        expectFree(48);
        count(pasta, 47, "11:50");
        expectFree(47);
    }

    @Test
    void theDifferenceIsWrittenDown() throws Exception {
        count(pasta, 48, "11:30");
        read("batches/" + pasta + "/movements").andExpect(jsonPath("$[*].boxes", contains(50, -2)));
    }
}
