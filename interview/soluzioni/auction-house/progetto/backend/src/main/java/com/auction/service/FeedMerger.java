package com.auction.service;

import com.auction.dto.Activity;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import org.springframework.stereotype.Component;

/** Makes one list out of many. Each of them has the newest activity first, and so has the result. */
@Component
public class FeedMerger {

    public List<Activity> latest(List<List<Activity>> feeds, int howMany) {
        PriorityQueue<Place> heads = new PriorityQueue<>(Comparator.comparing(Place::at).reversed());
        for (List<Activity> feed : feeds) {
            if (!feed.isEmpty()) {
                heads.add(new Place(feed, 0));
            }
        }
        List<Activity> merged = new ArrayList<>();
        while (merged.size() < howMany && !heads.isEmpty()) {
            Place newest = heads.poll();
            merged.add(newest.activity());
            if (newest.hasNext()) {
                heads.add(newest.next());
            }
        }
        return merged;
    }

    /** A feed and how far we have read it. */
    private record Place(List<Activity> feed, int index) {

        Activity activity() {
            return feed.get(index);
        }

        Instant at() {
            return activity().at();
        }

        boolean hasNext() {
            return index + 1 < feed.size();
        }

        Place next() {
            return new Place(feed, index + 1);
        }
    }
}
