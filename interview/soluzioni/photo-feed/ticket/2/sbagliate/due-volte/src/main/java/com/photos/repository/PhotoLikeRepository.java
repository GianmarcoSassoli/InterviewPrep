package com.photos.repository;

import com.photos.model.PhotoLike;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhotoLikeRepository extends JpaRepository<PhotoLike, Long> {

    void deleteByPhotoIdAndPersonId(long photoId, long personId);

    void deleteByPhotoId(long photoId);
}
