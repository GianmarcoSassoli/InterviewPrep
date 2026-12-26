package com.payments;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class ShopNoteTest extends PaymentsTest {

    @Test
    void theOfficeCanWriteNotes() throws Exception {
        for (String text : new String[] {"First call", "Second call"}) {
            api.perform(post("/api/shops/" + shop.getId() + "/notes")
                    .contentType(MediaType.TEXT_PLAIN)
                    .content(text));
        }
        read("notes").andExpect(jsonPath("$", contains("Second call", "First call")));
    }
}
