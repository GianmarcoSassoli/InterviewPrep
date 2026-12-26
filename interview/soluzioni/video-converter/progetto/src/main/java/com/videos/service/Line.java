package com.videos.service;

import com.videos.model.Video;
import com.videos.model.VideoState;
import com.videos.repository.VideoRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** The videos that wait to be converted. Customers take turns. */
@Component
public class Line {

    private final VideoRepository videos;

    public Line(VideoRepository videos) {
        this.videos = videos;
    }

    /** The next video to convert. */
    public Optional<Video> first() {
        List<Video> waiting = videos.findByStateOrderByWaitingSinceAscIdAsc(VideoState.WAITING);
        Map<Long, Long> perCustomer = videos.findByState(VideoState.CONVERTING).stream()
                .collect(Collectors.groupingBy(Line::customerOf, Collectors.counting()));
        return waiting.stream()
                .min(Comparator.comparing(video -> perCustomer.getOrDefault(customerOf(video), 0L)));
    }

    private static Long customerOf(Video video) {
        return video.getCustomer().getId();
    }
}
