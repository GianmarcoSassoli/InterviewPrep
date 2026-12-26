package com.photos.repository;

import com.photos.model.Follow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FollowRepository extends JpaRepository<Follow, Long> {

    boolean existsByWhoAndWhom(long who, long whom);

    void deleteByWhoAndWhom(long who, long whom);
}
