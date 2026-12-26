package com.streaming.repository;

import com.streaming.model.Stream;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StreamRepository extends JpaRepository<Stream, Long> {

    List<Stream> findByAccountIdOrderById(long accountId);

    List<Stream> findByAccountIdAndDevice(long accountId, String device);
}
