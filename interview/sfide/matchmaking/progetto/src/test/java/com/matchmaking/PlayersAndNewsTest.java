package com.matchmaking;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class PlayersAndNewsTest extends MatchmakingTest {

    private ResultActions send(String path, String json) throws Exception {
        return api.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void aNewPlayerStartsFrom1000() throws Exception {
        send("/api/players", "{\"name\": \"Ada\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating").value(1000));
        send("/api/players", "{\"name\": \"Ada\"}").andExpect(status().isConflict());
        send("/api/players", "{\"name\": \" \"}").andExpect(status().isBadRequest());
    }

    @Test
    void theLastFiveNewsAreShown() throws Exception {
        for (int i = 1; i <= 6; i++) {
            send("/api/news", "{\"text\": \"News %d\"}".formatted(i)).andExpect(status().isCreated());
            waitMinutes(1);
        }

        api.perform(get("/api/news"))
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].text").value("News 6"));
    }
}
