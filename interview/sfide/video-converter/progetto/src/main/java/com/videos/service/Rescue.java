package com.videos.service;

import com.videos.model.Video;
import com.videos.model.VideoState;
import com.videos.repository.VideoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Takes back the videos of the machines that no longer answer. */
@Service
public class Rescue {

    private static final int MINUTES = 5;
    private static final int MAX_ATTEMPTS = 3;

    private final VideoRepository videos;
    private final Clock clock;

    public Rescue(VideoRepository videos, Clock clock) {
        this.videos = videos;
        this.clock = clock;
    }

    @Scheduled(cron = "${videos.rescue}")
    @Transactional
    public void run() {
        LocalDateTime limit = LocalDateTime.now(clock).minusMinutes(MINUTES);
        for (Video video : videos.findByStateAndStartedAtBefore(VideoState.CONVERTING, limit)) {
            if (video.getAttempts() < MAX_ATTEMPTS) {
                video.backInLine();
            }
        }
    }
}
