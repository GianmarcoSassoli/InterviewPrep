package com.photos.repository;

import com.photos.model.Photo;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PhotoRepository extends JpaRepository<Photo, Long> {

    /** The photos of the people that somebody follows, the newest first, after a given one. */
    @Query("""
            select p from Photo p
            where p.author.id in (select f.whom from Follow f where f.who = :viewer)
                and (p.postedAt < :time or p.postedAt = :time and p.id < :id)
            order by p.postedAt desc, p.id desc
            """)
    List<Photo> findFeed(long viewer, LocalDateTime time, long id, Limit limit);

    /** Whoever asks for the same photo waits for this one to finish. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Photo p where p.id = :id")
    Photo lock(long id);
}
