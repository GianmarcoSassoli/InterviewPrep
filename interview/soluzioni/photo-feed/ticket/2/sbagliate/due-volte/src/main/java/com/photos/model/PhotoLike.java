package com.photos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** Somebody likes a photo. */
@Entity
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
