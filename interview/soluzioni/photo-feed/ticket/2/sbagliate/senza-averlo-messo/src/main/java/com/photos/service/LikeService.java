package com.photos.service;

import com.photos.model.Person;
import com.photos.model.Photo;
import com.photos.model.PhotoLike;
import com.photos.repository.PersonRepository;
import com.photos.repository.PhotoLikeRepository;
import com.photos.repository.PhotoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Who likes a photo. */
@Service
@Transactional
public class LikeService {

    private final PhotoLikeRepository likes;
    private final PhotoRepository rows;
    private final PersonRepository people;
    private final PhotoService photos;
    private final NoticeService notices;

    public LikeService(
            PhotoLikeRepository likes,
            PhotoRepository rows,
            PersonRepository people,
            PhotoService photos,
            NoticeService notices) {
        this.likes = likes;
        this.rows = rows;
        this.people = people;
        this.photos = photos;
        this.notices = notices;
    }

    public void like(long viewer, long photoId) {
        Photo photo = photos.open(viewer, photoId);
        Person person = people.findById(viewer).orElseThrow();
        rows.lock(photoId);
        if (!likes.existsByPhotoIdAndPersonId(photoId, viewer)) {
            likes.save(new PhotoLike(photoId, viewer));
            notices.liked(photo, person);
        }
    }

    public void unlike(long viewer, long photoId) {
        Photo photo = photos.open(viewer, photoId);
        rows.lock(photoId);
        if (likes.existsByPhotoIdAndPersonId(photoId, viewer)) {
            likes.deleteByPhotoIdAndPersonId(photoId, viewer);
        } else {
            likes.findFirstByPhotoId(photoId).ifPresent(likes::delete);
        }
        notices.unliked(photo, people.findById(viewer).orElseThrow());
    }

    /** How many people like a photo. */
    public long count(Photo photo) {
        return likes.countByPhotoId(photo.getId());
    }
}
