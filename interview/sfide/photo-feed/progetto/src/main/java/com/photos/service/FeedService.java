package com.photos.service;

import com.photos.model.Photo;
import com.photos.repository.PhotoRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

/** The new photos of the people that somebody follows, some at a time. */
@Service
public class FeedService {

    private static final int SIZE = 5;

    /** @param next what to send to get the photos that come after these, or null */
    public record Part(List<Photo> photos, String next) {}

    private final PhotoRepository photos;

    public FeedService(PhotoRepository photos) {
        this.photos = photos;
    }

    /** @param from the {@code next} of the part before, or null to begin */
    public Part feed(long viewer, String from) {
        int page = from == null ? 0 : Integer.parseInt(from);
        List<Photo> found = photos.findFeed(viewer, PageRequest.of(page, SIZE));
        String next = found.size() < SIZE ? null : String.valueOf(page + 1);
        return new Part(found, next);
    }
}
