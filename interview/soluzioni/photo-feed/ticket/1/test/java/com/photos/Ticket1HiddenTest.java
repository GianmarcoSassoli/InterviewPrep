package com.photos;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class Ticket1HiddenTest extends PhotosTest {

    private final List<String> seen = new ArrayList<>();

    @BeforeEach
    void follow() throws Exception {
        begin(ada, "follow", leo);
    }

    /** Scrolls down once. Returns what to ask next. */
    private String scroll(String from) throws Exception {
        String json = feed(ada, from).andReturn().getResponse().getContentAsString();
        seen.addAll(JsonPath.<List<String>>read(json, "$.photos[*].caption"));
        return JsonPath.read(json, "$.next");
    }

    private void scrollToTheEnd(String from) throws Exception {
        String next = from;
        for (int i = 0; i < 20 && next != null; i++) {
            next = scroll(next);
        }
    }

    private List<Long> photos(int count) throws Exception {
        List<Long> ids = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            ids.add(photo(leo, "P" + i));
        }
        return ids;
    }

    @Test
    void newPhotosDoNotPushTheOldOnesDown() throws Exception {
        photos(8);
        String next = scroll(null);
        photo(leo, "New1");
        photo(leo, "New2");
        scrollToTheEnd(next);
        assertThat(seen).containsExactly("P8", "P7", "P6", "P5", "P4", "P3", "P2", "P1");
    }

    @Test
    void deletedPhotosDoNotHideTheOthers() throws Exception {
        List<Long> ids = photos(8);
        String next = scroll(null);
        remove(leo, ids.get(3));
        remove(leo, ids.get(5));
        scrollToTheEnd(next);
        assertThat(seen).containsExactly("P8", "P7", "P6", "P5", "P4", "P3", "P2", "P1");
    }

    @Test
    void photosOfTheSameMomentAreAllThere() throws Exception {
        List<String> all = new ArrayList<>();
        photo(leo, "Before");
        for (int i = 0; i < 12; i++) {
            photoAtTheSameTime(leo, "Wedding" + i);
            all.add("Wedding" + i);
        }
        all.add("Before");
        scrollToTheEnd(scroll(null));
        assertThat(seen).containsExactlyInAnyOrderElementsOf(all);
    }
}
