package com.rooms.repository;

import com.rooms.model.Meeting;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingRepository extends JpaRepository<Meeting, Long> {

    /** Whether a room is taken, even partly, between two moments. */
    boolean existsByRoomIdAndStartsAtLessThanAndEndsAtGreaterThan(Long roomId, Instant end, Instant start);

    /** The meetings of a period, by room. */
    List<Meeting> findByStartsAtGreaterThanEqualAndStartsAtLessThanOrderByRoomIdDescStartsAtAsc(
            Instant from, Instant to);

    List<Meeting> findBySeriesIsNotNullOrderByStartsAtAsc();

    void deleteBySeriesAndStartsAtGreaterThanEqual(String series, Instant from);
}
