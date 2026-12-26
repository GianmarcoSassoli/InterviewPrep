package com.photos;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.photos.model.Person;
import com.photos.repository.BlockRepository;
import com.photos.repository.CommentRepository;
import com.photos.repository.FollowRepository;
import com.photos.repository.NoticeRepository;
import com.photos.repository.PersonRepository;
import com.photos.repository.PhotoLikeRepository;
import com.photos.repository.PhotoRepository;
import com.photos.repository.SavedPhotoRepository;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Starts the application with four people, Ada, Leo, Mia and Omar, who do not follow anybody. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestClock.class)
abstract class PhotosTest {

    @Autowired MockMvc api;
    @Autowired TestClock clock;
    @Autowired PersonRepository people;
    @Autowired PhotoRepository photos;
    @Autowired PhotoLikeRepository likes;
    @Autowired CommentRepository comments;
    @Autowired NoticeRepository notices;
    @Autowired SavedPhotoRepository saved;
    @Autowired FollowRepository follows;
    @Autowired BlockRepository blocks;

    Person ada;
    Person leo;
    Person mia;
    Person omar;

    @BeforeEach
    void startWithFourPeople() {
        saved.deleteAll();
        notices.deleteAll();
        comments.deleteAll();
        likes.deleteAll();
        photos.deleteAll();
        follows.deleteAll();
        blocks.deleteAll();
        people.deleteAll();
        clock.reset();
        ada = people.save(new Person("Ada"));
        leo = people.save(new Person("Leo"));
        mia = people.save(new Person("Mia"));
        omar = people.save(new Person("Omar"));
    }

    private static String as(Person person) {
        return "?as=" + person.getId();
    }

    /** A new photo, one minute after the last one. Returns its number. */
    long photo(Person author, String caption) throws Exception {
        clock.advance(Duration.ofMinutes(1));
        return photoAtTheSameTime(author, caption);
    }

    long photoAtTheSameTime(Person author, String caption) throws Exception {
        String json = api.perform(post("/api/photos" + as(author) + "&caption=" + caption))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.<Number>read(json, "$.id").longValue();
    }

    ResultActions open(Person viewer, long photo) throws Exception {
        return api.perform(get("/api/photos/" + photo + as(viewer)));
    }

    ResultActions remove(Person author, long photo) throws Exception {
        return api.perform(delete("/api/photos/" + photo + as(author)));
    }

    ResultActions like(Person person, long photo) throws Exception {
        return api.perform(put("/api/photos/" + photo + "/like" + as(person)));
    }

    ResultActions unlike(Person person, long photo) throws Exception {
        return api.perform(delete("/api/photos/" + photo + "/like" + as(person)));
    }

    ResultActions comment(Person person, long photo, String text) throws Exception {
        return api.perform(post("/api/photos/" + photo + "/comments" + as(person))
                .contentType(MediaType.TEXT_PLAIN)
                .content(text));
    }

    /** @param what follow or block */
    ResultActions begin(Person person, String what, Person other) throws Exception {
        return api.perform(put("/api/people/" + other.getId() + "/" + what + as(person)));
    }

    /** @param what follow or block */
    ResultActions stop(Person person, String what, Person other) throws Exception {
        return api.perform(delete("/api/people/" + other.getId() + "/" + what + as(person)));
    }

    /** @param from the next of the part before, or null */
    ResultActions feed(Person person, String from) throws Exception {
        String rest = from == null ? "" : "&from=" + from;
        return api.perform(get("/api/feed" + as(person) + rest));
    }

    ResultActions noticesOf(Person person) throws Exception {
        return api.perform(get("/api/notices" + as(person)));
    }

    void readNotices(Person person) throws Exception {
        api.perform(post("/api/notices/read" + as(person))).andExpect(status().isOk());
    }
}
