package com.photos.service;

import com.photos.model.Notice;
import com.photos.model.Person;
import com.photos.model.Photo;
import com.photos.repository.NoticeRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tells the authors what happens to their photos. */
@Service
@Transactional
public class NoticeService {

    private final NoticeRepository notices;

    public NoticeService(NoticeRepository notices) {
        this.notices = notices;
    }

    public void liked(Photo photo, Person person) {
        String text = person.getName() + " likes your photo " + photo.getCaption();
        notices.save(new Notice(photo, text));
    }

    /** What an author has not read yet, the oldest first. */
    public List<String> newFor(long author) {
        return notices.findByPhotoAuthorIdAndAlreadyReadFalseOrderById(author).stream()
                .map(Notice::getText)
                .toList();
    }

    public void readAll(long author) {
        notices.findByPhotoAuthorIdAndAlreadyReadFalseOrderById(author)
                .forEach(notice -> notice.setAlreadyRead(true));
    }
}
