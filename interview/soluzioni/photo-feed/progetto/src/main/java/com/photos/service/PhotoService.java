package com.photos.service;

import com.photos.model.Comment;
import com.photos.model.Person;
import com.photos.model.Photo;
import com.photos.repository.CommentRepository;
import com.photos.repository.NoticeRepository;
import com.photos.repository.PersonRepository;
import com.photos.repository.PhotoLikeRepository;
import com.photos.repository.PhotoRepository;
import com.photos.repository.SavedPhotoRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The photos and what people write under them. */
@Service
@Transactional
public class PhotoService {

    private final PhotoRepository photos;
    private final PersonRepository people;
    private final CommentRepository comments;
    private final PhotoLikeRepository likes;
    private final NoticeRepository notices;
    private final SavedPhotoRepository saved;
    private final Relations relations;
    private final Clock clock;

    public PhotoService(
            PhotoRepository photos,
            PersonRepository people,
            CommentRepository comments,
            PhotoLikeRepository likes,
            NoticeRepository notices,
            SavedPhotoRepository saved,
            Relations relations,
            Clock clock) {
        this.photos = photos;
        this.people = people;
        this.comments = comments;
        this.likes = likes;
        this.notices = notices;
        this.saved = saved;
        this.relations = relations;
        this.clock = clock;
    }

    public Photo post(long author, String caption) {
        Person person = people.findById(author).orElseThrow();
        return photos.save(new Photo(person, caption, LocalDateTime.now(clock)));
    }

    /** A photo, if the viewer can see it. */
    public Photo open(long viewer, long photoId) {
        Photo photo = photos.findById(photoId).orElseThrow();
        if (relations.hiddenFrom(viewer).contains(photo.getAuthor().getId())) {
            throw new NoSuchElementException("Photo not found");
        }
        return photo;
    }

    public List<Comment> commentsFor(long viewer, long photoId) {
        Set<Long> hidden = relations.hiddenFrom(viewer);
        return comments.findByPhotoIdOrderById(photoId).stream()
                .filter(comment -> !hidden.contains(comment.getAuthor().getId()))
                .toList();
    }

    public void comment(long author, long photoId, String text) {
        open(author, photoId);
        comments.save(new Comment(photoId, people.findById(author).orElseThrow(), text));
    }

    public void delete(long author, long photoId) {
        Photo photo = photos.findById(photoId).orElseThrow();
        if (photo.getAuthor().getId() != author) {
            throw new ConflictException("Only the author can delete a photo");
        }
        comments.deleteByPhotoId(photoId);
        likes.deleteByPhotoId(photoId);
        saved.deleteByPhotoId(photoId);
        notices.deleteAll(notices.findByPhotoId(photoId));
        photos.delete(photo);
    }
}
