package com.payments;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.payments.model.Shop;
import com.payments.repository.PaymentRepository;
import com.payments.repository.PayoutRepository;
import com.payments.repository.RefundRepository;
import com.payments.repository.ShopNoteRepository;
import com.payments.repository.ShopRepository;
import com.payments.service.PayoutService;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Starts the application on 10 March 2026 with one shop. Evenings come only when a test says so. */
@SpringBootTest(properties = "payments.payouts=-")
@AutoConfigureMockMvc
@Import({TestClock.class, TestBank.class})
abstract class PaymentsTest {

    @Autowired MockMvc api;
    @Autowired TestClock clock;
    @Autowired TestBank bank;
    @Autowired PayoutService payoutService;
    @Autowired ShopRepository shops;
    @Autowired PaymentRepository payments;
    @Autowired RefundRepository refunds;
    @Autowired PayoutRepository payouts;
    @Autowired ShopNoteRepository notes;

    Shop shop;
    private int lastKey = 0;

    @BeforeEach
    void startWithOneShop() {
        notes.deleteAll();
        refunds.deleteAll();
        payments.deleteAll();
        payouts.deleteAll();
        shops.deleteAll();
        clock.reset();
        bank.reset();
        shop = shops.save(new Shop("Flowers"));
    }

    ResultActions pay(String key, String card, int cents) throws Exception {
        String json = "{\"key\": \"%s\", \"card\": \"%s\", \"cents\": %d}".formatted(key, card, cents);
        return api.perform(post("/api/shops/" + shop.getId() + "/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    /** A new payment that works. Returns its number. */
    long paid(int cents) throws Exception {
        String answer = pay("key" + ++lastKey, "card", cents)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(answer, "$.id").longValue();
    }

    ResultActions refund(long payment, int cents) throws Exception {
        return api.perform(post("/api/payments/" + payment + "/refunds?cents=" + cents));
    }

    /** The shops get their money, then a new day begins. */
    void evening() {
        payoutService.payShops();
        clock.advance(Duration.ofDays(1));
    }

    /** @param what payouts, or statement?month=2026-03 */
    ResultActions read(String what) throws Exception {
        return api.perform(get("/api/shops/" + shop.getId() + "/" + what));
    }
}
