package com.photos;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class PeopleTest extends PhotosTest {

    @Test
    void whoIsBlockedDisappears() throws Exception {
        begin(ada, "follow", leo);
        long beach = photo(leo, "Beach");
        begin(ada, "block", leo).andExpect(status().isOk());

        feed(ada, null).andExpect(jsonPath("$.photos.length()").value(0));
        open(ada, beach).andExpect(status().isNotFound());
        stop(ada, "block", leo);
        open(ada, beach).andExpect(status().isOk());
    }

    @Test
    void anAuthorHearsAboutTheLikes() throws Exception {
        long beach = photo(leo, "Beach");
        like(ada, beach);
        noticesOf(leo).andExpect(jsonPath("$", contains("Ada likes your photo Beach")));
        noticesOf(ada).andExpect(jsonPath("$.length()").value(0));

        readNotices(leo);
        noticesOf(leo).andExpect(jsonPath("$.length()").value(0));
    }
}
