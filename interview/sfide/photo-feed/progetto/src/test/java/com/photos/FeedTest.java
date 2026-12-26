package com.photos;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;

class FeedTest extends PhotosTest {

    @Test
    void theNewestPhotosComeFirst() throws Exception {
        begin(ada, "follow", leo);
        begin(ada, "follow", mia);
        photo(leo, "Beach");
        photo(mia, "Dog");
        photo(omar, "Car");
        photo(leo, "Lunch");

        feed(ada, null)
                .andExpect(jsonPath("$.photos[*].caption", contains("Lunch", "Dog", "Beach")))
                .andExpect(jsonPath("$.photos[*].author", contains("Leo", "Mia", "Leo")))
                .andExpect(jsonPath("$.next").isEmpty());
        stop(ada, "follow", leo);
        feed(ada, null).andExpect(jsonPath("$.photos[*].caption", contains("Dog")));
    }

    @Test
    void thePhotosArriveFiveAtATime() throws Exception {
        begin(ada, "follow", leo);
        for (int i = 1; i <= 7; i++) {
            photo(leo, "P" + i);
        }
        String first = feed(ada, null)
                .andExpect(jsonPath("$.photos[*].caption", contains("P7", "P6", "P5", "P4", "P3")))
                .andReturn().getResponse().getContentAsString();

        feed(ada, JsonPath.read(first, "$.next"))
                .andExpect(jsonPath("$.photos[*].caption", contains("P2", "P1")))
                .andExpect(jsonPath("$.next").isEmpty());
    }
}
