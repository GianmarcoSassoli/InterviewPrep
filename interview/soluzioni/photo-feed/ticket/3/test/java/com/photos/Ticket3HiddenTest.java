package com.photos;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class Ticket3HiddenTest extends PhotosTest {

    @Test
    void whoIsBlockedDoesNotSeeAnythingEither() throws Exception {
        begin(leo, "follow", ada);
        begin(ada, "block", leo);
        long beach = photo(ada, "Beach");
        feed(leo, null).andExpect(jsonPath("$.photos.length()").value(0));
        open(leo, beach).andExpect(status().isNotFound());
        like(leo, beach).andExpect(status().isNotFound());
        comment(leo, beach, "I see you").andExpect(status().isNotFound());
        open(mia, beach).andExpect(status().isOk());
    }

    @Test
    void theirCommentsAreHiddenUnderThePhotosOfOthers() throws Exception {
        long dog = photo(mia, "Dog");
        comment(leo, dog, "Hello");
        comment(ada, dog, "Cute");
        comment(omar, dog, "Wow");
        begin(ada, "block", leo);
        open(ada, dog).andExpect(jsonPath("$.comments[*].text", contains("Cute", "Wow")));
        open(leo, dog).andExpect(jsonPath("$.comments[*].text", contains("Hello", "Wow")));
        open(mia, dog).andExpect(jsonPath("$.comments[*].text", contains("Hello", "Cute", "Wow")));
    }

    @Test
    void whoIsBlockedCannotFollowAgain() throws Exception {
        begin(leo, "follow", ada);
        begin(ada, "block", leo);
        begin(leo, "follow", ada);
        photo(ada, "Beach");
        feed(leo, null).andExpect(jsonPath("$.photos.length()").value(0));
    }

    @Test
    void afterUnblockingEverybodyDecidesAgain() throws Exception {
        begin(leo, "follow", ada);
        begin(ada, "follow", leo);
        long beach = photo(ada, "Beach");
        photo(leo, "Car");
        begin(ada, "block", leo);
        stop(ada, "block", leo);
        open(leo, beach).andExpect(status().isOk());
        feed(leo, null).andExpect(jsonPath("$.photos.length()").value(0));
        feed(ada, null).andExpect(jsonPath("$.photos.length()").value(0));
        begin(leo, "follow", ada).andExpect(status().isOk());
        feed(leo, null).andExpect(jsonPath("$.photos[*].caption", contains("Beach")));
    }
}
