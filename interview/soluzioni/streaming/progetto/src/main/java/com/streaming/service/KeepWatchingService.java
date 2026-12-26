package com.streaming.service;

import com.streaming.model.Progress;
import com.streaming.model.Video;
import com.streaming.repository.ProgressRepository;
import com.streaming.repository.VideoRepository;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Remembers where people have stopped and proposes how to go on. */
@Service
@Transactional
public class KeepWatchingService {

    /** The end of a video, with the names of the actors. Nobody watches it. */
    private static final int CREDITS_MINUTES = 5;

    /** What to play and from which minute. */
    public record Proposal(long videoId, String show, int season, int number, int minute) {

        static Proposal of(Video video, int minute) {
            return new Proposal(
                    video.getId(), video.getShow(), video.getSeason(), video.getNumber(), minute);
        }
    }

    private final ProgressRepository progress;
    private final VideoRepository videos;

    public KeepWatchingService(ProgressRepository progress, VideoRepository videos) {
        this.progress = progress;
        this.videos = videos;
    }

    /** @param watchedAt when it happened: a phone without network tells it later */
    public void save(long accountId, long videoId, int minute, LocalDateTime watchedAt) {
        Optional<Progress> known = progress.findByAccountIdAndVideoId(accountId, videoId);
        if (known.isEmpty()) {
            Video video = videos.findById(videoId).orElseThrow();
            progress.save(new Progress(accountId, video, minute, watchedAt));
        } else if (!watchedAt.isBefore(known.get().getWatchedAt())) {
            known.get().update(minute, watchedAt);
        }
    }

    /** One proposal for every show, starting from the last one watched. */
    public List<Proposal> proposalsFor(long accountId) {
        Set<String> shows = new HashSet<>();
        return progress.findByAccountIdOrderByWatchedAtDesc(accountId).stream()
                .filter(last -> shows.add(last.getVideo().getShow()))
                .flatMap(last -> proposalAfter(last).stream())
                .toList();
    }

    private Optional<Proposal> proposalAfter(Progress last) {
        Video video = last.getVideo();
        if (last.getMinuteReached() < video.getMinutes() - CREDITS_MINUTES) {
            return Optional.of(Proposal.of(video, last.getMinuteReached()));
        }
        return next(video).map(next -> Proposal.of(next, 0));
    }

    private Optional<Video> next(Video video) {
        return videos.findByShowOrderBySeasonAscNumberAsc(video.getShow()).stream()
                .dropWhile(other -> !other.getId().equals(video.getId()))
                .skip(1)
                .findFirst();
    }
}
