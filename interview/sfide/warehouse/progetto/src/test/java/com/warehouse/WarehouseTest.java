package com.warehouse;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.warehouse.model.Product;
import com.warehouse.repository.BatchRepository;
import com.warehouse.repository.CustomerOrderRepository;
import com.warehouse.repository.MovementRepository;
import com.warehouse.repository.OrderLineRepository;
import com.warehouse.repository.PickRepository;
import com.warehouse.repository.ProductRepository;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Starts the application on 10 March 2026 at 10, with two products, yoghurt and pasta, and no boxes. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestClock.class)
abstract class WarehouseTest {

    @Autowired MockMvc api;
    @Autowired TestClock clock;
    @Autowired ProductRepository products;
    @Autowired BatchRepository batches;
    @Autowired MovementRepository movements;
    @Autowired CustomerOrderRepository orders;
    @Autowired OrderLineRepository lines;
    @Autowired PickRepository picks;

    @BeforeEach
    void startEmpty() {
        picks.deleteAll();
        lines.deleteAll();
        orders.deleteAll();
        movements.deleteAll();
        batches.deleteAll();
        products.deleteAll();
        clock.reset();
        products.save(new Product("yoghurt", "Yoghurt"));
        products.save(new Product("pasta", "Pasta"));
    }

    private static long idIn(ResultActions answer) throws Exception {
        String json = answer.andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(json, "$.id").longValue();
    }

    /** New boxes. Returns the number of the batch. @param expires for example 2026-04-30, or null */
    long arrive(String product, String place, int quantity, String expires) throws Exception {
        String day = expires == null ? "null" : "\"" + expires + "\"";
        return idIn(api.perform(post("/api/batches")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"product\": \"%s\", \"place\": \"%s\", \"quantity\": %d, \"expires\": %s}"
                        .formatted(product, place, quantity, day))));
    }

    /** @param boxes for example "yoghurt": 3, "pasta": 1 */
    ResultActions tryToOrder(String boxes) throws Exception {
        return api.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"customer\": \"Corner Shop\", \"boxes\": {" + boxes + "}}"));
    }

    long order(String product, int quantity) throws Exception {
        return idIn(tryToOrder("\"" + product + "\": " + quantity));
    }

    /** @param what cancel or ship */
    ResultActions tell(long order, String what) throws Exception {
        return api.perform(post("/api/orders/" + order + "/" + what));
    }

    ResultActions change(long order, String product, int quantity) throws Exception {
        return api.perform(
                put("/api/orders/" + order + "/boxes/" + product + "?quantity=" + quantity));
    }

    /** @param path for example products/yoghurt/batches */
    ResultActions read(String path) throws Exception {
        return api.perform(get("/api/" + path));
    }

    /** Somebody writes how many boxes there were at a time of today, for example 09:30. */
    ResultActions count(long batch, int counted, String time) throws Exception {
        return api.perform(post("/api/batches/" + batch + "/count?counted=" + counted
                + "&time=2026-03-10T" + time));
    }

    void waitMinutes(int minutes) {
        clock.advance(Duration.ofMinutes(minutes));
    }
}
