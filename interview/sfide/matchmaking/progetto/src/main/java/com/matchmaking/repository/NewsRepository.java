package com.matchmaking.repository;

import com.matchmaking.model.News;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsRepository extends JpaRepository<News, Long> {

    List<News> findTop5ByOrderByPublishedAtDescIdDesc();
}
