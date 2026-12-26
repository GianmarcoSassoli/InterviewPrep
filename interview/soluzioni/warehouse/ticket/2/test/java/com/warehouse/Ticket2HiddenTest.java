package com.warehouse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.warehouse.model.Batch;
import com.warehouse.model.Pick;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest extends WarehouseTest {

    @BeforeEach
    void twoPlaces() throws Exception {
        arrive("yoghurt", "A1", 4, "2026-04-10");
        arrive("yoghurt", "A2", 8, "2026-05-10");
    }

    private void expectBoxes(Integer... quantities) throws Exception {
        read("products/yoghurt/batches").andExpect(jsonPath("$[*].quantity", contains(quantities)));
    }

    /** All the boxes are either free or put aside. */
    private void expectAside(int boxes) {
        assertThat(picks.findAll().stream().mapToInt(Pick::getQuantity).sum()).isEqualTo(boxes);
        assertThat(batches.findAll().stream().mapToInt(Batch::getQuantity).sum())
                .isEqualTo(12 - boxes);
    }

    @Test
    void everyBoxGoesBackToItsPlace() throws Exception {
        long order = order("yoghurt", 10);
        expectBoxes(0, 2);
        tell(order, "cancel").andExpect(status().isOk());
        expectBoxes(4, 8);
    }

    @Test
    void whoWantsFewerBoxesGivesTheOthersBack() throws Exception {
        long order = order("yoghurt", 10);
        change(order, "yoghurt", 5).andExpect(status().isOk());
        expectAside(5);
        change(order, "yoghurt", 1).andExpect(status().isOk());
        expectAside(1);
        tell(order, "cancel");
        expectBoxes(4, 8);
    }

    @Test
    void whoWantsMoreGetsOnlyTheDifference() throws Exception {
        long order = order("yoghurt", 3);
        change(order, "yoghurt", 6).andExpect(status().isOk());
        expectAside(6);
        change(order, "yoghurt", 6).andExpect(status().isOk());
        expectAside(6);
        tell(order, "cancel");
        expectBoxes(4, 8);
    }
}
