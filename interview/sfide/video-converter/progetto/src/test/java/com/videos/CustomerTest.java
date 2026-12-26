package com.videos;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class CustomerTest extends VideosTest {

    @Test
    void anUploadedFileCanBeOpened() throws Exception {
        long party = upload(ada, "Party", "some dancing");

        api.perform(get("/api/videos/" + party + "/file"))
                .andExpect(content().bytes("some dancing".getBytes()));
    }

    @Test
    void aDeletedVideoIsGone() throws Exception {
        long party = upload(ada, "Party");
        api.perform(delete("/api/videos/" + party)).andExpect(status().isNoContent());

        api.perform(get("/api/customers/" + ada.getId() + "/videos"))
                .andExpect(jsonPath("$.length()").value(0));
        api.perform(get("/api/videos/" + party + "/file")).andExpect(status().isNotFound());
    }

    @Test
    void aVideoCannotBeDeletedWhileAMachineHasIt() throws Exception {
        long party = upload(ada, "Party");
        next("M1");
        api.perform(delete("/api/videos/" + party)).andExpect(status().isConflict());
    }

    @Test
    void theFilesAreKeptForThirtyDays() throws Exception {
        long party = upload(ada, "Party");
        clock.advance(Duration.ofDays(29));
        storage.cleanUp();
        api.perform(get("/api/videos/" + party + "/file")).andExpect(status().isOk());

        clock.advance(Duration.ofDays(2));
        storage.cleanUp();
        api.perform(get("/api/videos/" + party + "/file")).andExpect(status().isNotFound());
        expectState(ada, party, "WAITING");
    }
}
