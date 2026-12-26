package com.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.helpdesk.model.Colleague;
import com.helpdesk.repository.ColleagueRepository;
import com.helpdesk.repository.MessageRepository;
import com.helpdesk.repository.RequestRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Starts the application on Tuesday 10 March 2026 at 10, with one colleague, Nora. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestClock.class)
abstract class HelpDeskTest {

    @Autowired MockMvc api;
    @Autowired TestClock clock;
    @Autowired ColleagueRepository colleagues;
    @Autowired RequestRepository requests;
    @Autowired MessageRepository messages;

    @BeforeEach
    void startWithNora() {
        messages.deleteAll();
        requests.deleteAll();
        colleagues.deleteAll();
        clock.reset();
        colleague("Nora");
    }

    void colleague(String name) {
        colleagues.save(new Colleague(name));
    }

    /** A new request. Returns its number. */
    long request(String subject, boolean urgent) throws Exception {
        String json = "{\"customer\": \"Ada\", \"subject\": \"%s\", \"urgent\": %b, \"text\": \"Help\"}"
                .formatted(subject, urgent);
        String answer = api.perform(
                        post("/api/requests").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(answer, "$.id").longValue();
    }

    /** @param what ask, answer or close */
    ResultActions tell(long request, String what) throws Exception {
        return api.perform(post("/api/requests/" + request + "/" + what)
                .contentType(MediaType.TEXT_PLAIN)
                .content("Some words"));
    }

    /** @param what the number of a request, or late */
    ResultActions read(Object what) throws Exception {
        return api.perform(get("/api/requests/" + what));
    }

    ResultActions away(String colleague, boolean value) throws Exception {
        return api.perform(put("/api/colleagues/" + colleague + "/away?value=" + value));
    }

    ResultActions requestsOf(String colleague) throws Exception {
        return api.perform(get("/api/colleagues/" + colleague + "/requests"));
    }
}
