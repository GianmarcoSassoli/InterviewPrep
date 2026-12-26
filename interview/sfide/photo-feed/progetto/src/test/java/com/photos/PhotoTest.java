package com.photos;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class PhotoTest extends PhotosTest {

    @Test
    void aPhotoHasLikesAndComments() throws Exception {
        long beach = photo(leo, "Beach");
        like(ada, beach).andExpect(status().isOk());
        like(mia, beach);
        unlike(ada, beach).andExpect(status().isOk());
        comment(ada, beach, "Nice!").andExpect(status().isOk());

        open(omar, beach)
                .andExpect(jsonPath("$.photo.author").value("Leo"))
                .andExpect(jsonPath("$.photo.likes").value(1))
                .andExpect(jsonPath("$.comments[*].author", contains("Ada")))
                .andExpect(jsonPath("$.comments[*].text", contains("Nice!")));
    }

    @Test
    void onlyTheAuthorCanDeleteAPhoto() throws Exception {
        long beach = photo(leo, "Beach");
        like(ada, beach);
        comment(ada, beach, "Nice!");
        remove(ada, beach).andExpect(status().isConflict());
        remove(leo, beach).andExpect(status().isOk());

        open(ada, beach).andExpect(status().isNotFound());
        noticesOf(leo).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void aPhotoCanBeSaved() throws Exception {
        for (String caption : new String[] {"Beach", "Lunch"}) {
            String path = "/api/saved/" + photo(leo, caption) + "?as=" + ada.getId();
            api.perform(put(path)).andExpect(status().isOk());
            api.perform(put(path));
        }
        api.perform(get("/api/saved?as=" + ada.getId()))
                .andExpect(jsonPath("$", contains("Lunch", "Beach")));
    }
}
