package com.videos.service;

import com.videos.model.StoredFile;
import com.videos.repository.StoredFileRepository;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Keeps the uploaded files for some time. The hash of the content is their name. */
@Service
@Transactional
public class Storage {

    private static final int DAYS = 30;

    private final StoredFileRepository files;
    private final Clock clock;

    public Storage(StoredFileRepository files, Clock clock) {
        this.files = files;
        this.clock = clock;
    }

    /** Saves a file and returns its hash. */
    public String save(byte[] content) {
        String hash = hashOf(content);
        LocalDateTime now = LocalDateTime.now(clock);
        files.findById(hash).ifPresentOrElse(
                known -> known.setSavedAt(now),
                () -> files.save(new StoredFile(hash, content, now)));
        return hash;
    }

    /** Empty if the file is no longer there. */
    public Optional<byte[]> open(String hash) {
        return files.findById(hash).map(StoredFile::getContent);
    }

    public void delete(String hash) {
        files.deleteById(hash);
    }

    @Scheduled(cron = "${videos.clean-up}")
    public void cleanUp() {
        files.deleteAll(files.findBySavedAtBefore(LocalDateTime.now(clock).minusDays(DAYS)));
    }

    private static String hashOf(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
