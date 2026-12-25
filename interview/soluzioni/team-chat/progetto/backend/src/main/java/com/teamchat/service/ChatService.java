package com.teamchat.service;

import com.teamchat.dto.ChatView;
import com.teamchat.error.NotFoundException;
import com.teamchat.model.Chat;
import com.teamchat.model.Message;
import com.teamchat.model.Person;
import com.teamchat.repository.ChatRepository;
import com.teamchat.repository.MessageRepository;
import com.teamchat.repository.PersonRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final ChatRepository chats;
    private final MessageRepository messages;
    private final PersonRepository people;
    private final ReadMarks marks;

    public ChatService(
            ChatRepository chats, MessageRepository messages, PersonRepository people, ReadMarks marks) {
        this.chats = chats;
        this.messages = messages;
        this.people = people;
        this.marks = marks;
    }

    public List<ChatView> chatsOf(Long me) {
        Person person = person(me);
        return chats.findByMembersIdOrderByLastActivityDesc(me).stream()
                .map(chat -> view(chat, person))
                .toList();
    }

    /** The direct chat with another person. The first time it has to be created. */
    @Transactional
    public ChatView directChat(Long me, Long other) {
        if (me.equals(other)) {
            throw new IllegalArgumentException("Choose another person");
        }
        Chat chat = chats.findByMembersIdOrderByLastActivityDesc(me).stream()
                .filter(candidate -> candidate.isDirect() && candidate.hasMember(other))
                .findFirst()
                .orElseGet(() -> createDirect(me, other));
        return view(chat, person(me));
    }

    private Chat createDirect(Long me, Long other) {
        Chat chat = chats.save(Chat.direct(person(me), person(other)));
        log.info("New direct chat {} between {} and {}", chat.getId(), me, other);
        return chat;
    }

    private ChatView view(Chat chat, Person me) {
        String lastMessage = messages.findFirstByChatIdOrderByIdDesc(chat.getId())
                .map(Message::getText)
                .orElse("");
        long lastRead = marks.lastRead(chat.getId(), me.getId());
        List<Message> unread =
                messages.findByChatIdAndIdGreaterThanAndSenderIdNot(chat.getId(), lastRead, me.getId());
        boolean mentioned = unread.stream().anyMatch(message -> message.mentions(me));
        return new ChatView(chat.getId(), chat.nameFor(me), lastMessage, unread.size(), mentioned);
    }

    private Person person(Long id) {
        return people.findById(id).orElseThrow(() -> new NotFoundException("Person", id));
    }
}
