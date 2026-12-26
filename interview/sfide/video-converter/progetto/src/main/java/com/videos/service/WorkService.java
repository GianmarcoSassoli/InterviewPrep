package com.videos.service;

import com.videos.model.Video;
import com.videos.repository.VideoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** What the machines ask and tell. */
@Service
public class WorkService {

    private static final int MAX_ATTEMPTS = 3;

    private final VideoRepository videos;
    private final Line line;
    private final Notifier notifier;
    private final Clock clock;

    public WorkService(VideoRepository videos, Line line, Notifier notifier, Clock clock) {
        this.videos = videos;
        this.line = line;
        this.notifier = notifier;
        this.clock = clock;
    }

    /** A free machine asks for work. Empty if there is nothing to do. */
    @Transactional
    public Optional<Video> next(String machine) {
        Optional<Video> first = line.first();
        first.ifPresent(video -> video.giveTo(machine, LocalDateTime.now(clock)));
        return first;
    }

    /** A machine sends a sign every minute while it converts. */
    @Transactional
    public void sign(String machine, long videoId) {
        Video video = videos.findById(videoId).orElseThrow();
        video.sign(LocalDateTime.now(clock));
    }

    @Transactional
    public void done(String machine, long videoId) {
        Video video = videos.findById(videoId).orElseThrow();
        video.ready();
        notifier.ready(video);
    }

    @Transactional
    public void failed(String machine, long videoId) {
        Video video = videos.findById(videoId).orElseThrow();
        interrupted(video);
    }

    /** The conversion has stopped: another machine tries, but not forever. */
    @Transactional
    public void interrupted(Video video) {
        if (video.getAttempts() < MAX_ATTEMPTS) {
            video.backInLine();
        } else {
            video.failed();
            notifier.failed(video);
        }
    }
}
