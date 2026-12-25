package com.drive;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class DriveApiTest extends DriveTest {

    @Autowired MockMvc api;

    @Test
    void withoutAChoiceTheMainFolderOpens() throws Exception {
        file(main, "plan.pdf");

        api.perform(get("/api/folders/open").param("me", paola.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value("EDITOR"))
                .andExpect(jsonPath("$.files[0].name").value("plan.pdf"));
    }

    @Test
    void anUnknownFileIsNotFound() throws Exception {
        api.perform(get("/api/files/999999/versions")).andExpect(status().isNotFound());
    }
}
