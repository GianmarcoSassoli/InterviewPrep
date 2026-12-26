package com.photos.service;

import com.photos.model.Photo;
import com.photos.repository.PhotoRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;

/** The new photos of the people that somebody follows, some at a time. */
@Service
public class FeedService {

    private static final int SIZE = 5;

    /** @param next what to send to get the photos that come after these, or null */
    public record Part(List<Photo> photos, String next) {}

    /** The last photo that somebody has seen. Photos of the same moment go by id. */
    private record Cursor(LocalDateTime time, long id) {

        private static final Cursor START =
                new Cursor(LocalDateTime.of(9999, 1, 1, 0, 0), Long.MAX_VALUE);

        static Cursor parse(String text) {
            String[] parts = text.split("_");
            return new Cursor(LocalDateTime.parse(parts[0]), Long.parseLong(parts[1]));
        }

        String asText() {
            return time + "_" + id;
        }
    }

    private final PhotoRepository photos;

    public FeedService(PhotoRepository photos) {
        this.photos = photos;
    }

    /** @param from the {@code next} of the part before, or null to begin */
    public Part feed(long viewer, String from) {
        Cursor last = from == null ? Cursor.START : Cursor.parse(from);
        if (from != null && photos.findById(last.id()).isEmpty()) {
            return new Part(List.of(), null);
        }
        List<Photo> found = photos.findFeed(viewer, last.time(), last.id(), Limit.of(SIZE));
        String next = found.size() < SIZE ? null : after(found.getLast());
        return new Part(found, next);
    }

    private static String after(Photo photo) {
        return new Cursor(photo.getPostedAt(), photo.getId()).asText();
    }
}
