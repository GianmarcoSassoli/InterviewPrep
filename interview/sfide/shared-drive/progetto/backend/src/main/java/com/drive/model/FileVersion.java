package com.drive.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "versions")
public class FileVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DriveFile file;

    private int number;
    private long bytes;

    protected FileVersion() {
    }

    public FileVersion(DriveFile file, int number, long bytes) {
        this.file = file;
        this.number = number;
        this.bytes = bytes;
    }

    public Long getId() {
        return id;
    }

    public DriveFile getFile() {
        return file;
    }

    public int getNumber() {
        return number;
    }

    public long getBytes() {
        return bytes;
    }
}
