package com.bank;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class BankApiTest extends BankTest {

    @Autowired MockMvc api;

    @Test
    void theAccountShowsWhatIsLeft() throws Exception {
        pay("Dentist", "180");

        api.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].balance").value(820.0))
                .andExpect(jsonPath("$[0].spentThisMonth").value(180.0));
    }

    @Test
    void anUnknownAccountIsNotFound() throws Exception {
        api.perform(get("/api/accounts/999999/movements")).andExpect(status().isNotFound());
    }
}
