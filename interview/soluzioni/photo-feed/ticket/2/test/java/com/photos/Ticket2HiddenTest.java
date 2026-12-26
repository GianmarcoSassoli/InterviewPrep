package com.photos;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.photos.model.Person;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket2HiddenTest extends PhotosTest {

    private long beach;

    @BeforeEach
    void photo() throws Exception {
        begin(ada, "follow", leo);
        beach = photo(leo, "Beach");
    }

    private void expectLikes(int count) throws Exception {
        open(omar, beach).andExpect(jsonPath("$.photo.likes").value(count));
        feed(ada, null).andExpect(jsonPath("$.photos[0].likes").value(count));
    }

    @Test
    void aPersonCountsOnce() throws Exception {
        for (int i = 0; i < 5; i++) {
            like(ada, beach).andExpect(status().isOk());
        }
        expectLikes(1);
        like(mia, beach);
        expectLikes(2);
    }

    @Test
    void whoDidNotLikeItCannotTakeALikeAway() throws Exception {
        unlike(ada, beach).andExpect(status().isOk());
        expectLikes(0);
        like(mia, beach);
        unlike(ada, beach);
        expectLikes(1);
        unlike(mia, beach);
        unlike(mia, beach);
        expectLikes(0);
    }

    @Test
    void whenALikeIsTakenAwayNothingIsLeft() throws Exception {
        like(ada, beach);
        like(ada, beach);
        unlike(ada, beach);
        expectLikes(0);
        like(ada, beach);
        expectLikes(1);
    }

    /** Everybody presses the heart in the same moment. */
    private void likeTogether(List<Person> crowd) throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        try (ExecutorService threads = Executors.newFixedThreadPool(crowd.size())) {
            for (Person person : crowd) {
                threads.submit(() -> {
                    start.await();
                    return like(person, beach);
                });
            }
            start.countDown();
        }
    }

    @Test
    void manyPeopleInTheSameSecondAllCount() throws Exception {
        List<Person> crowd = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            crowd.add(people.save(new Person("Fan" + i)));
        }
        for (int round = 0; round < 5; round++) {
            beach = photo(leo, "Beach" + round);
            likeTogether(crowd);
            expectLikes(8);
        }
    }

    @Test
    void aPersonWithTwoTelephonesCountsOnce() throws Exception {
        for (int round = 0; round < 5; round++) {
            beach = photo(leo, "Beach" + round);
            likeTogether(List.of(mia, mia, mia, mia, mia, mia));
            expectLikes(1);
        }
    }
}
