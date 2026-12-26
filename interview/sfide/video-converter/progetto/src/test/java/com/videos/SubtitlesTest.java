package com.videos;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class SubtitlesTest extends VideosTest {

    @Test
    void aVideoHasSubtitlesInManyLanguages() throws Exception {
        String path = "/api/videos/" + upload(ada, "Party") + "/subtitles/";
        api.perform(put(path + "en").contentType(MediaType.TEXT_PLAIN).content("Hi"));
        api.perform(put(path + "en").contentType(MediaType.TEXT_PLAIN).content("Hello"))
                .andExpect(status().isOk());

        api.perform(get(path + "en")).andExpect(jsonPath("$.text").value("Hello"));
        api.perform(get(path + "it")).andExpect(status().isNotFound());
    }
}
