package com.photos.repository;

import com.photos.model.PhotoLike;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhotoLikeRepository extends JpaRepository<PhotoLike, Long> {

    boolean existsByPhotoIdAndPersonId(long photoId, long personId);

    long countByPhotoId(long photoId);

    java.util.Optional<PhotoLike> findFirstByPhotoId(long photoId);

    void deleteByPhotoIdAndPersonId(long photoId, long personId);

    void deleteByPhotoId(long photoId);
}
