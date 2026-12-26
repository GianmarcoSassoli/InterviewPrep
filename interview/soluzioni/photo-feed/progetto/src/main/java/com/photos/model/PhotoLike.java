package com.photos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** Somebody likes a photo. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"photo_id", "person_id"}))
public class PhotoLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long photoId;
    private long personId;

    protected PhotoLike() {}

    public PhotoLike(long photoId, long personId) {
        this.photoId = photoId;
        this.personId = personId;
    }
}
