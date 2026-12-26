package com.photos.repository;

import com.photos.model.Block;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockRepository extends JpaRepository<Block, Long> {

    boolean existsByWhoAndWhom(long who, long whom);

    void deleteByWhoAndWhom(long who, long whom);

    List<Block> findByWhoOrWhom(long who, long whom);
}
