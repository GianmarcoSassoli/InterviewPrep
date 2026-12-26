package com.photos.repository;

import com.photos.model.Notice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    List<Notice> findByPhotoAuthorIdAndAlreadyReadFalseOrderById(long author);

    List<Notice> findByPhotoId(long photoId);
}
