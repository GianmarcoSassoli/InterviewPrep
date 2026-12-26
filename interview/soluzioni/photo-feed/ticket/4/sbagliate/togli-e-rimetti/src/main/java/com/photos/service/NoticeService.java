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
        List<Notice> known = notices.findByPhotoId(photo.getId());
        boolean alreadyTold = known.stream()
                .anyMatch(notice -> !notice.isAlreadyRead() && notice.isAbout(person));
        if (alreadyTold || person.is(photo.getAuthor())) {
            return;
        }
        Notice notice = known.stream()
                .filter(old -> !old.isAlreadyRead())
                .findFirst()
                .orElseGet(() -> new Notice(photo));
        notice.add(person);
        notices.save(notice);
    }

    /** If the author has not read it yet, there is nothing to tell any more. */
    public void unliked(Photo photo, Person person) {
        for (Notice notice : notices.findByPhotoId(photo.getId())) {
            if (!notice.isAlreadyRead()) {
                notice.remove(person);
                if (notice.isEmpty()) {
                    notices.delete(notice);
                }
            }
        }
    }

    /** What an author has not read yet, the oldest first. */
    public List<String> newFor(long author) {
        return notices.findByPhotoAuthorIdAndAlreadyReadFalseOrderById(author).stream()
                .map(Notice::text)
                .toList();
    }

    public void readAll(long author) {
        notices.findByPhotoAuthorIdAndAlreadyReadFalseOrderById(author)
                .forEach(notice -> notice.setAlreadyRead(true));
    }
}
