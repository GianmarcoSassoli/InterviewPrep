package com.videos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class Ticket4HiddenTest extends VideosTest {

    private void expectOpens(long video, String text) throws Exception {
        api.perform(get("/api/videos/" + video + "/file"))
                .andExpect(status().isOk())
                .andExpect(content().bytes(text.getBytes()));
    }

    private void remove(long video) throws Exception {
        api.perform(delete("/api/videos/" + video)).andExpect(status().isNoContent());
    }

    @Test
    void theSameFileUploadedTwiceSurvives() throws Exception {
        long first = upload(ada, "Party", "dancing");
        long second = upload(ada, "PartyAgain", "dancing");
        remove(first);
        expectOpens(second, "dancing");
    }

    @Test
    void theFileOfAnotherCustomerSurvives() throws Exception {
        long mine = upload(ada, "Party", "dancing");
        long his = upload(leo, "Dance", "dancing");
        remove(mine);
        expectOpens(his, "dancing");
    }

    @Test
    void theLastVideoTakesTheFileAway() throws Exception {
        long mine = upload(ada, "Party", "dancing");
        long his = upload(leo, "Dance", "dancing");
        upload(leo, "Beach", "waves");
        remove(his);
        remove(mine);
        assertThat(files.count()).isEqualTo(1);
    }

    @Test
    void uploadingAgainStartsTheThirtyDaysAgain() throws Exception {
        upload(ada, "Party", "dancing");
        clock.advance(Duration.ofDays(20));
        long again = upload(leo, "Dance", "dancing");
        clock.advance(Duration.ofDays(20));
        storage.cleanUp();
        expectOpens(again, "dancing");
        clock.advance(Duration.ofDays(11));
        storage.cleanUp();
        api.perform(get("/api/videos/" + again + "/file")).andExpect(status().isNotFound());
    }
}
