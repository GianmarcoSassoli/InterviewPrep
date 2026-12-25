package com.music;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.music.model.Song;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class MusicApiTest extends MusicTest {

    @Autowired MockMvc api;

    @Test
    void theMostPlayedSongsComeFirst() throws Exception {
        player.start(party, false);
        player.next();
        player.previous();

        api.perform(get("/api/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mostPlayed[0].title").value("A"))
                .andExpect(jsonPath("$.mostPlayed[0].plays").value(2));
    }

    @Test
    void twoSongsCanHaveTheSameTitle() throws Exception {
        Song other = songs.save(new Song("A", "Night Buses", 200));
        player.start(playlist("Twins", other), false);
        player.start(party, false);

        api.perform(get("/api/history"))
                .andExpect(jsonPath("$.mostPlayed.length()").value(2))
                .andExpect(jsonPath("$.mostPlayed[0].plays").value(1));
    }

    @Test
    void anUnknownPlaylistIsNotFound() throws Exception {
        api.perform(post("/api/player/start?playlist=999999&shuffle=false")).andExpect(status().isNotFound());
    }
}
