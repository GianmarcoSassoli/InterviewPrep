package com.auction;

import static org.assertj.core.api.Assertions.assertThat;

import com.auction.dto.Activity;
import com.auction.service.FeedMerger;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class FeedMergerTest {

    private final FeedMerger merger = new FeedMerger();

    @Test
    void withoutActivityThereIsNothingToShow() {
        assertThat(merger.latest(List.of(List.of(), List.of()), 5)).isEmpty();
    }

    @Test
    void theNewestActivityOfAllTheListsComesFirst() {
        List<Activity> lamp = List.of(at("Lamp", 9), at("Lamp", 4), at("Lamp", 1));
        List<Activity> clock = List.of(at("Clock", 7), at("Clock", 6));

        assertThat(merger.latest(List.of(lamp, clock), 10))
                .extracting(activity -> activity.at().getEpochSecond())
                .containsExactly(9L, 7L, 6L, 4L, 1L);
    }

    @Test
    void onlyTheLatestAreShown() {
        List<Activity> lamp = List.of(at("Lamp", 9), at("Lamp", 4));
        List<Activity> clock = List.of(at("Clock", 7), at("Clock", 6));

        assertThat(merger.latest(List.of(lamp, clock), 2))
                .extracting(Activity::lot)
                .containsExactly("Lamp", "Clock");
    }

    private Activity at(String lot, int second) {
        return new Activity(lot, "Carla", Instant.ofEpochSecond(second));
    }
}
