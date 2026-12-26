package com.videos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import java.time.LocalDateTime;

/** A file as it was uploaded. Files with the same content are kept once. */
@Entity
public class StoredFile {

    @Id
    private String hash;

    @Lob
    private byte[] content;

    private LocalDateTime savedAt;

    protected StoredFile() {}

    public StoredFile(String hash, byte[] content, LocalDateTime savedAt) {
        this.hash = hash;
        this.content = content;
        this.savedAt = savedAt;
    }

    public byte[] getContent() {
        return content;
    }

    public void setSavedAt(LocalDateTime savedAt) {
        this.savedAt = savedAt;
    }
}
