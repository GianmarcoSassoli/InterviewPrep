package com.library.repository;

import com.library.model.Hold;
import com.library.model.HoldStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HoldRepository extends JpaRepository<Hold, Long> {

    List<Hold> findByStatusInOrderByRequestedAtAsc(Collection<HoldStatus> statuses);

    Optional<Hold> findByBookIdAndStatus(Long bookId, HoldStatus status);

    Optional<Hold> findFirstByBookIdAndStatusOrderByRequestedAtDesc(Long bookId, HoldStatus status);

    boolean existsByBookIdAndMemberIdAndStatusIn(Long bookId, Long memberId, Collection<HoldStatus> statuses);

    int countByBookIdAndStatus(Long bookId, HoldStatus status);

    int countByBookIdAndStatusAndRequestedAtBefore(Long bookId, HoldStatus status, LocalDateTime requestedAt);
}
