package com.shelter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class ShelterApiTest extends ShelterTest {

    @Autowired MockMvc api;

    @Test
    void theSearchListsThePets() throws Exception {
        dog("Luna");

        api.perform(get("/api/pets").param("species", "DOG"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Luna"))
                .andExpect(jsonPath("$[0].size").value("SMALL"));
    }

    @Test
    void anUnknownPetIsNotFound() throws Exception {
        String body = "{\"person\": \"Irene\"}";

        api.perform(post("/api/pets/999999/adoption").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }
}
