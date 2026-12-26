package com.videos.web;

import com.videos.model.Video;
import com.videos.model.VideoState;
import java.time.LocalDateTime;

record VideoView(long id, String title, VideoState state, LocalDateTime startedAt) {

    static VideoView of(Video video) {
        return new VideoView(
                video.getId(), video.getTitle(), video.getState(), video.getStartedAt());
    }
}
