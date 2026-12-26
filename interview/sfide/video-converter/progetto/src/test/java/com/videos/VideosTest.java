package com.videos;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.videos.model.Customer;
import com.videos.repository.CustomerRepository;
import com.videos.repository.NoticeRepository;
import com.videos.repository.StoredFileRepository;
import com.videos.repository.SubtitlesRepository;
import com.videos.repository.VideoRepository;
import com.videos.service.Rescue;
import com.videos.service.Storage;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Starts the application with two customers, Ada and Leo. Night jobs run only when a test asks. */
@SpringBootTest(properties = {"videos.rescue=-", "videos.clean-up=-"})
@AutoConfigureMockMvc
@Import(TestClock.class)
abstract class VideosTest {

    @Autowired MockMvc api;
    @Autowired TestClock clock;
    @Autowired Rescue rescue;
    @Autowired Storage storage;
    @Autowired CustomerRepository customers;
    @Autowired VideoRepository videos;
    @Autowired StoredFileRepository files;
    @Autowired NoticeRepository notices;
    @Autowired SubtitlesRepository subtitles;

    Customer ada;
    Customer leo;

    @BeforeEach
    void twoCustomers() {
        subtitles.deleteAll();
        notices.deleteAll();
        videos.deleteAll();
        files.deleteAll();
        customers.deleteAll();
        clock.reset();
        ada = customers.save(new Customer("Ada"));
        leo = customers.save(new Customer("Leo"));
    }

    void waitMinutes(int minutes) {
        clock.advance(Duration.ofMinutes(minutes));
    }

    /** Uploads a video whose content is its title, one minute after the last thing that happened. */
    long upload(Customer customer, String title) throws Exception {
        return upload(customer, title, title);
    }

    long upload(Customer customer, String title, String content) throws Exception {
        waitMinutes(1);
        String answer = api.perform(
                        post("/api/customers/" + customer.getId() + "/videos?title=" + title)
                                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                                .content(content.getBytes()))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return idIn(answer);
    }

    /** The id of the video given to a machine, or null. */
    Long next(String machine) throws Exception {
        String answer = api.perform(post("/api/machines/" + machine + "/next"))
                .andReturn().getResponse().getContentAsString();
        return answer.isEmpty() ? null : idIn(answer);
    }

    /** @param what sign, done or failed */
    ResultActions tell(String machine, long video, String what) throws Exception {
        return api.perform(post("/api/machines/" + machine + "/videos/" + video + "/" + what));
    }

    void expectState(Customer customer, long video, String state) throws Exception {
        api.perform(get("/api/customers/" + customer.getId() + "/videos"))
                .andExpect(jsonPath("$[?(@.id == " + video + ")].state", hasItem(state)));
    }

    void expectNotices(Customer customer, String... texts) throws Exception {
        ResultActions answer = api.perform(get("/api/customers/" + customer.getId() + "/notices"));
        answer.andExpect(jsonPath("$.length()").value(texts.length));
        for (int i = 0; i < texts.length; i++) {
            answer.andExpect(jsonPath("$[" + i + "]").value(texts[i]));
        }
    }

    private static long idIn(String json) {
        return JsonPath.<Number>read(json, "$.id").longValue();
    }
}
