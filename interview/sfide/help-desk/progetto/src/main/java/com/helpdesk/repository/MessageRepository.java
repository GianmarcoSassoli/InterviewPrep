package com.helpdesk.repository;

import com.helpdesk.model.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByRequestIdOrderById(long requestId);
}
