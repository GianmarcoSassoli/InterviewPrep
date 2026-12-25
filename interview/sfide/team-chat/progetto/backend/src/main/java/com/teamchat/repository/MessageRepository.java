package com.teamchat.repository;

import com.teamchat.model.Message;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByChatIdOrderByIdAsc(Long chatId);

    Optional<Message> findFirstByChatIdOrderByIdDesc(Long chatId);

    /** What the others wrote in a chat after a given message. */
    List<Message> findByChatIdAndIdGreaterThanAndSenderIdNot(Long chatId, Long messageId, Long personId);

    List<Message> findByChatMembersIdOrderByIdDesc(Long personId);
}
