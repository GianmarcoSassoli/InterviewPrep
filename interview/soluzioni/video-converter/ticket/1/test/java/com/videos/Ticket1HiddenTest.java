package com.videos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

class Ticket1HiddenTest extends VideosTest {

    private static final int MACHINES = 5;
    private static final int ROUNDS = 20;

    @Test
    void machinesThatAskTogetherGetDifferentVideos() throws Exception {
        for (int i = 0; i < MACHINES * ROUNDS; i++) {
            upload(i % 2 == 0 ? ada : leo, "Video" + i);
        }
        List<Long> given = new ArrayList<>();
        try (ExecutorService pool = Executors.newFixedThreadPool(MACHINES)) {
            for (int round = 0; round < ROUNDS; round++) {
                CyclicBarrier together = new CyclicBarrier(MACHINES);
                List<Future<Long>> answers = new ArrayList<>();
                for (int m = 0; m < MACHINES; m++) {
                    String machine = "M" + m;
                    answers.add(pool.submit(() -> {
                        together.await();
                        return ask(machine);
                    }));
                }
                for (Future<Long> answer : answers) {
                    if (answer.get() != null) {
                        given.add(answer.get());
                    }
                }
            }
        }
        for (Long video = ask("last"); video != null; video = ask("last")) {
            given.add(video);
        }
        assertThat(given).doesNotHaveDuplicates().hasSize(MACHINES * ROUNDS);
    }

    private Long ask(String machine) throws Exception {
        MockHttpServletResponse answer =
                api.perform(post("/api/machines/" + machine + "/next")).andReturn().getResponse();
        assertThat(answer.getStatus()).isLessThan(500);
        String text = answer.getContentAsString();
        boolean given = answer.getStatus() == 200 && !text.isEmpty();
        return given ? JsonPath.<Number>read(text, "$.id").longValue() : null;
    }

    @Test
    void theCustomerIsToldOnce() throws Exception {
        long party = upload(ada, "Party");
        next("M1");
        tell("M1", party, "done").andExpect(status().isOk());
        tell("M1", party, "done").andExpect(status().isOk());
        expectNotices(ada, "Your video Party is ready");
    }

    @Test
    void aMachineThatHasLostTheVideoDoesNotCount() throws Exception {
        long party = upload(ada, "Party");
        next("M1");
        waitMinutes(6);
        rescue.run();
        assertThat(next("M2")).isEqualTo(party);
        tell("M1", party, "done");
        expectState(ada, party, "CONVERTING");
        expectNotices(ada);
        tell("M1", party, "failed");
        expectState(ada, party, "CONVERTING");
        tell("M2", party, "done").andExpect(status().isOk());
        expectState(ada, party, "READY");
        expectNotices(ada, "Your video Party is ready");
    }
}
