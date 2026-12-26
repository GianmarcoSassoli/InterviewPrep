package com.photos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Person author;

    private String caption;
    private LocalDateTime postedAt;
    private int likes = 0;

    protected Photo() {}

    public Photo(Person author, String caption, LocalDateTime postedAt) {
        this.author = author;
        this.caption = caption;
        this.postedAt = postedAt;
    }

    public Long getId() {
        return id;
    }

    public Person getAuthor() {
        return author;
    }

    public String getCaption() {
        return caption;
    }

    public LocalDateTime getPostedAt() {
        return postedAt;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }
}
