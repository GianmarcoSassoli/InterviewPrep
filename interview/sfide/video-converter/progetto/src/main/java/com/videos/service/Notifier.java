package com.videos.service;

import com.videos.model.Notice;
import com.videos.model.Video;
import com.videos.repository.NoticeRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** Writes to the customers. */
@Component
public class Notifier {

    private final NoticeRepository notices;
    private final Clock clock;

    public Notifier(NoticeRepository notices, Clock clock) {
        this.notices = notices;
        this.clock = clock;
    }

    public void ready(Video video) {
        send(video, "Your video " + video.getTitle() + " is ready");
    }

    public void failed(Video video) {
        send(video, "We could not convert your video " + video.getTitle());
    }

    private void send(Video video, String text) {
        notices.save(new Notice(video.getCustomer().getId(), text, LocalDateTime.now(clock)));
    }
}
