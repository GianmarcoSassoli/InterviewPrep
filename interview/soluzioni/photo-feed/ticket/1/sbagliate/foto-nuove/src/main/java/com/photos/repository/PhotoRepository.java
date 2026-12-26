package com.photos.repository;

import com.photos.model.Photo;
import jakarta.persistence.LockModeType;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PhotoRepository extends JpaRepository<Photo, Long> {

    /** The photos of the people that somebody follows, the newest first. */
    @Query("""
            select p from Photo p
            where p.author.id in (select f.whom from Follow f where f.who = :viewer)
            order by p.postedAt desc
            """)
    List<Photo> findFeed(long viewer, Pageable page);

    /** Whoever asks for the same photo waits for this one to finish. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Photo p where p.id = :id")
    Photo lock(long id);
}
