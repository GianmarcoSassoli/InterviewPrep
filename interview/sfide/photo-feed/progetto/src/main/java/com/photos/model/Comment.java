package com.photos.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long photoId;

    @ManyToOne(optional = false)
    private Person author;

    private String text;

    protected Comment() {}

    public Comment(long photoId, Person author, String text) {
        this.photoId = photoId;
        this.author = author;
        this.text = text;
    }

    public Person getAuthor() {
        return author;
    }

    public String getText() {
        return text;
    }
}
