package com.videos.service;

import com.videos.model.Video;
import com.videos.model.VideoState;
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
    public Optional<Video> next(String machine) {
        Optional<Video> first = line.first();
        while (first.isPresent()) {
            long id = first.get().getId();
            if (videos.give(id, machine, LocalDateTime.now(clock)) == 1) {
                return videos.findById(id);
            }
            first = line.first();
        }
        return Optional.empty();
    }

    /** A machine sends a sign every minute while it converts. */
    @Transactional
    public void sign(String machine, long videoId) {
        Video video = videos.findById(videoId).orElseThrow();
        checkIsWith(machine, video);
        video.sign(LocalDateTime.now(clock));
    }

    @Transactional
    public void done(String machine, long videoId) {
        Video video = videos.findById(videoId).orElseThrow();
        checkIsWith(machine, video);
        if (video.getState() == VideoState.CONVERTING) {
            video.ready();
            notifier.ready(video);
        }
    }

    @Transactional
    public void failed(String machine, long videoId) {
        Video video = videos.findById(videoId).orElseThrow();
        checkIsWith(machine, video);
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

    private void checkIsWith(String machine, Video video) {
        if (!video.isWith(machine)) {
            throw new ConflictException("Video " + video.getId() + " is not with " + machine);
        }
    }
}
