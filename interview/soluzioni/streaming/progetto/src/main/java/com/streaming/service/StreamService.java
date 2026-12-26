package com.streaming.service;

import com.streaming.model.Account;
import com.streaming.model.Stream;
import com.streaming.model.Video;
import com.streaming.repository.AccountRepository;
import com.streaming.repository.StreamRepository;
import com.streaming.repository.VideoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Which screens are watching. Their number depends on the plan. */
@Service
@Transactional
public class StreamService {

    private final StreamRepository streams;
    private final AccountRepository accounts;
    private final VideoRepository videos;
    private final Clock clock;

    public StreamService(
            StreamRepository streams,
            AccountRepository accounts,
            VideoRepository videos,
            Clock clock) {
        this.streams = streams;
        this.accounts = accounts;
        this.videos = videos;
        this.clock = clock;
    }

    /** A device starts playing a video. */
    public void start(long accountId, String device, long videoId) {
        Account account = accounts.findById(accountId).orElseThrow();
        Video video = videos.findById(videoId).orElseThrow();
        stop(accountId, device);
        checkThereIsRoom(account);
        streams.save(new Stream(account, device, video, LocalDateTime.now(clock)));
    }

    /** The signal that a device sends every minute. */
    public void signal(long accountId, String device) {
        Stream stream = streams.findByAccountIdAndDevice(accountId, device).stream()
                .findFirst()
                .orElseThrow();
        LocalDateTime now = LocalDateTime.now(clock);
        if (!stream.isActive(now)) {
            checkThereIsRoom(stream.getAccount());
        }
        stream.signal(now);
    }

    public void stop(long accountId, String device) {
        streams.deleteAll(streams.findByAccountIdAndDevice(accountId, device));
    }

    public List<Stream> watchingNow(long accountId) {
        LocalDateTime now = LocalDateTime.now(clock);
        return streams.findByAccountIdOrderById(accountId).stream()
                .filter(stream -> stream.isActive(now))
                .toList();
    }

    private void checkThereIsRoom(Account account) {
        if (watchingNow(account.getId()).size() >= account.screens()) {
            throw new ConflictException("Too many screens are watching");
        }
    }
}
