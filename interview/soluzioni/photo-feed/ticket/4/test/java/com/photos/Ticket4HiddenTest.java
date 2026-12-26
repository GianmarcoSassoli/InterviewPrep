package com.photos;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket4HiddenTest extends PhotosTest {

    private long beach;

    @BeforeEach
    void photo() throws Exception {
        beach = photo(ada, "Beach");
    }

    private void expectNotices(String... texts) throws Exception {
        if (texts.length == 0) {
            noticesOf(ada).andExpect(jsonPath("$.length()").value(0));
        } else {
            noticesOf(ada).andExpect(jsonPath("$", containsInAnyOrder(texts)));
        }
    }

    @Test
    void aPhotoHasOneNotice() throws Exception {
        long dog = photo(ada, "Dog");
        like(leo, beach);
        like(mia, beach);
        expectNotices("Leo and 1 other like your photo Beach");
        like(omar, beach);
        like(mia, dog);
        expectNotices("Leo and 2 others like your photo Beach", "Mia likes your photo Dog");
    }

    @Test
    void nobodyHearsAboutTheirOwnLikes() throws Exception {
        like(ada, beach);
        expectNotices();
        like(leo, beach);
        expectNotices("Leo likes your photo Beach");
    }

    @Test
    void likingAgainAndAgainIsOneNotice() throws Exception {
        for (int i = 0; i < 4; i++) {
            like(leo, beach);
            unlike(leo, beach);
        }
        like(leo, beach);
        expectNotices("Leo likes your photo Beach");
        readNotices(ada);
        unlike(leo, beach);
        like(leo, beach);
        expectNotices();
    }

    @Test
    void aLikeTakenAwayDisappearsFromTheNotice() throws Exception {
        like(leo, beach);
        like(mia, beach);
        unlike(leo, beach);
        expectNotices("Mia likes your photo Beach");
        unlike(mia, beach);
        expectNotices();
    }

    @Test
    void afterReadingOnlyNewPeopleAreTold() throws Exception {
        like(leo, beach);
        readNotices(ada);
        like(mia, beach);
        like(omar, beach);
        noticesOf(ada).andExpect(jsonPath("$", contains("Mia and 1 other like your photo Beach")));
    }
}
