package com.photos.repository;

import com.photos.model.SavedPhoto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedPhotoRepository extends JpaRepository<SavedPhoto, Long> {

    boolean existsByPersonIdAndPhotoId(long personId, long photoId);

    List<SavedPhoto> findByPersonIdOrderByIdDesc(long personId);

    void deleteByPhotoId(long photoId);
}
