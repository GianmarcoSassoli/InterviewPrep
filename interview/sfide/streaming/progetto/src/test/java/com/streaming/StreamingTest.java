package com.streaming;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import com.streaming.model.Account;
import com.streaming.model.Plan;
import com.streaming.model.Video;
import com.streaming.repository.AccountRepository;
import com.streaming.repository.PaymentRepository;
import com.streaming.repository.ProgressRepository;
import com.streaming.repository.StreamRepository;
import com.streaming.repository.VideoRepository;
import com.streaming.service.PlanService;
import java.time.Duration;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Starts the application empty, on 10 March 2026. Renewals run only when a test asks for them. */
@SpringBootTest(properties = "streaming.renewals=-")
@AutoConfigureMockMvc
@Import(TestClock.class)
abstract class StreamingTest {

    static final LocalDate TODAY = LocalDate.of(2026, 3, 10);

    @Autowired MockMvc api;
    @Autowired TestClock clock;
    @Autowired AccountRepository accounts;
    @Autowired PaymentRepository payments;
    @Autowired VideoRepository videos;
    @Autowired StreamRepository streams;
    @Autowired ProgressRepository progress;
    @Autowired PlanService plans;

    @BeforeEach
    void startEmpty() {
        streams.deleteAll();
        progress.deleteAll();
        payments.deleteAll();
        accounts.deleteAll();
        videos.deleteAll();
        clock.reset();
    }

    /** An account that has paid until the day before the renewal. */
    Account account(Plan plan, int daysToRenewal) {
        return accounts.save(new Account("Ada", plan, TODAY.plusDays(daysToRenewal)));
    }

    Video film(String title, int minutes) {
        return episode(title, 1, 1, minutes);
    }

    Video episode(String show, int season, int number, int minutes) {
        return videos.save(new Video(show, season, number, minutes));
    }

    void waitMinutes(int minutes) {
        clock.advance(Duration.ofMinutes(minutes));
    }

    void waitDays(int days) {
        clock.advance(Duration.ofDays(days));
    }

    private static String path(Account account, String rest) {
        return "/api/accounts/" + account.getId() + rest;
    }

    ResultActions read(Account account, String what) throws Exception {
        return api.perform(get(path(account, what)));
    }

    ResultActions changePlan(Account account, Plan plan) throws Exception {
        return api.perform(put(path(account, "/plan?plan=" + plan)));
    }

    ResultActions start(Account account, String device, Video video) throws Exception {
        return api.perform(post(path(account, "/screens/" + device + "?video=" + video.getId())));
    }

    ResultActions signal(Account account, String device) throws Exception {
        return api.perform(put(path(account, "/screens/" + device)));
    }

    ResultActions stop(Account account, String device) throws Exception {
        return api.perform(delete(path(account, "/screens/" + device)));
    }

    /** @param at for example 2026-03-10T21:30 */
    ResultActions watched(Account account, Video video, int minute, String at) throws Exception {
        return api.perform(put(path(account,
                "/progress/" + video.getId() + "?minute=" + minute + "&at=" + at)));
    }
}
