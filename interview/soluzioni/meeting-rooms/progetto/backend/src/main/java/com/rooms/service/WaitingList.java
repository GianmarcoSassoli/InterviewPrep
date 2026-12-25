package com.rooms.service;

import com.rooms.error.NotFoundException;
import com.rooms.model.Priority;
import com.rooms.model.Request;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.function.Predicate;
import org.springframework.stereotype.Component;

/** Who is waiting for a room. Kept in memory, like the rest of the data. */
@Component
public class WaitingList {

    /** The most important first. With the same priority, who asked first. */
    private static final Comparator<Request> ORDER =
            Comparator.comparing(Request::getPriority).thenComparing(Request::getId);

    private final PriorityQueue<Request> queue = new PriorityQueue<>(ORDER);

    public synchronized void add(Request request) {
        queue.add(request);
    }

    public synchronized List<Request> all() {
        return queue.stream().sorted(ORDER).toList();
    }

    public synchronized void clear() {
        queue.clear();
    }

    /** Gives a request the highest priority. */
    public synchronized void raise(long requestId) {
        Request request = queue.stream()
                .filter(candidate -> candidate.getId() == requestId)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Request", requestId));
        queue.remove(request);
        request.setPriority(Priority.HIGH);
        queue.add(request);
    }

    /** Takes the first request that fits out of the list. The others keep waiting. */
    public synchronized Optional<Request> takeFirst(Predicate<Request> fits) {
        List<Request> skipped = new ArrayList<>();
        Request found = null;
        while (found == null && !queue.isEmpty()) {
            Request next = queue.poll();
            if (fits.test(next)) {
                found = next;
            } else {
                skipped.add(next);
            }
        }
        queue.addAll(skipped);
        return Optional.ofNullable(found);
    }
}
