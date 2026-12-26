package com.videos.repository;

import com.videos.model.Notice;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    List<Notice> findByCustomerIdOrderById(long customerId);
}
