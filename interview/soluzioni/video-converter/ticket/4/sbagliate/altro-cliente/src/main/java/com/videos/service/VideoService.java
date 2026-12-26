package com.videos.service;

import com.videos.model.Customer;
import com.videos.model.Video;
import com.videos.model.VideoState;
import com.videos.repository.CustomerRepository;
import com.videos.repository.VideoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** What the customers do with their videos. */
@Service
@Transactional
public class VideoService {

    private final VideoRepository videos;
    private final CustomerRepository customers;
    private final Storage storage;
    private final Clock clock;

    public VideoService(
            VideoRepository videos, CustomerRepository customers, Storage storage, Clock clock) {
        this.videos = videos;
        this.customers = customers;
        this.storage = storage;
        this.clock = clock;
    }

    public Video upload(long customerId, String title, byte[] content) {
        Customer customer = customers.findById(customerId).orElseThrow();
        String hash = storage.save(content);
        return videos.save(new Video(customer, title, hash, LocalDateTime.now(clock)));
    }

    public List<Video> videosOf(long customerId) {
        return videos.findByCustomerIdOrderById(customerId);
    }

    /** The file as it was uploaded. */
    public byte[] file(long videoId) {
        Video video = videos.findById(videoId).orElseThrow();
        return storage.open(video.getFileHash()).orElseThrow();
    }

    public void delete(long videoId) {
        Video video = videos.findById(videoId).orElseThrow();
        if (video.getState() == VideoState.CONVERTING) {
            throw new ConflictException("A machine is working on it");
        }
        videos.delete(video);
        if (!videos.existsByCustomerIdAndFileHash(
                video.getCustomer().getId(), video.getFileHash())) {
            storage.delete(video.getFileHash());
        }
    }
}
