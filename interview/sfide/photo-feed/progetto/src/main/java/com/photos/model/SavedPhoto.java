package com.photos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** A photo that somebody wants to find again. */
@Entity
public class SavedPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long personId;

    @ManyToOne(optional = false)
    private Photo photo;

    protected SavedPhoto() {}

    public SavedPhoto(long personId, Photo photo) {
        this.personId = personId;
        this.photo = photo;
    }

    public Photo getPhoto() {
        return photo;
    }
}
