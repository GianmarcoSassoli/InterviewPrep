package com.teamchat.service;

import com.teamchat.dto.MessageView;
import com.teamchat.error.NotFoundException;
import com.teamchat.model.Chat;
import com.teamchat.model.Message;
import com.teamchat.model.Person;
import com.teamchat.repository.ChatRepository;
import com.teamchat.repository.MessageRepository;
import com.teamchat.repository.PersonRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

    private final MessageRepository messages;
    private final ChatRepository chats;
    private final PersonRepository people;
    private final ReadMarks marks;

    public MessageService(
            MessageRepository messages, ChatRepository chats, PersonRepository people, ReadMarks marks) {
        this.messages = messages;
        this.chats = chats;
        this.people = people;
        this.marks = marks;
    }

    /** The whole conversation, oldest message first. */
    public List<MessageView> conversation(Long chatId, Long me) {
        chatOf(me, chatId);
        return messages.findByChatIdOrderByIdAsc(chatId).stream().map(MessageView::of).toList();
    }

    /** The person has seen everything written in the chat so far. */
    public void markAsRead(Long chatId, Long me) {
        chatOf(me, chatId);
        messages.findFirstByChatIdOrderByIdDesc(chatId)
                .ifPresent(last -> marks.mark(chatId, me, last.getId()));
    }

    @Transactional
    public MessageView send(Long chatId, Long me, String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Write something first");
        }
        Chat chat = chatOf(me, chatId);
        Person sender = people.findById(me).orElseThrow(() -> new NotFoundException("Person", me));

        Instant now = Instant.now();
        chat.setLastActivity(now);
        return MessageView.of(messages.save(new Message(chat, sender, text.strip(), now)));
    }

    /** The messages with all the words of the text, the most recent first. */
    public List<MessageView> search(Long me, String text) {
        List<String> words = List.of(text.toLowerCase().strip().split("\\s+"));
        return messages.findByChatMembersIdOrderByIdDesc(me).stream()
                .filter(message -> words.stream().allMatch(message.getText().toLowerCase()::contains))
                .map(MessageView::of)
                .toList();
    }

    /** For those who are not in a chat, it is as if it did not exist. */
    private Chat chatOf(Long me, Long chatId) {
        return chats.findById(chatId)
                .filter(chat -> chat.hasMember(me))
                .orElseThrow(() -> new NotFoundException("Chat", chatId));
    }
}
