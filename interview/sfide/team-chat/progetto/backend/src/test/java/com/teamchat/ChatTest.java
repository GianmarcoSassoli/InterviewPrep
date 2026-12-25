package com.teamchat;

import com.teamchat.dto.ChatView;
import com.teamchat.model.Chat;
import com.teamchat.model.Person;
import com.teamchat.repository.ChatRepository;
import com.teamchat.repository.MessageRepository;
import com.teamchat.repository.PersonRepository;
import com.teamchat.service.ChatService;
import com.teamchat.service.MessageService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application with one group, "Design": Nina, Leo and Leonard are in it, Sara is not. */
@SpringBootTest(properties = "chat.sample-data=false")
abstract class ChatTest {

    @Autowired PersonRepository people;
    @Autowired ChatRepository chats;
    @Autowired MessageRepository messages;
    @Autowired ChatService chatService;
    @Autowired MessageService messageService;

    Person nina;
    Person leo;
    Person leonard;
    Person sara;
    Chat design;

    @BeforeEach
    void team() {
        messages.deleteAll();
        chats.deleteAll();
        people.deleteAll();
        nina = people.save(new Person("Nina"));
        leo = people.save(new Person("Leo"));
        leonard = people.save(new Person("Leonard"));
        sara = people.save(new Person("Sara"));
        design = chats.save(Chat.group("Design", List.of(nina, leo, leonard)));
    }

    void write(Chat chat, Person sender, String text) {
        messageService.send(chat.getId(), sender.getId(), text);
    }

    void read(Chat chat, Person person) {
        messageService.markAsRead(chat.getId(), person.getId());
    }

    /** The chat as a member sees it in the list. */
    ChatView seenBy(Person person, Chat chat) {
        return chatService.chatsOf(person.getId()).stream()
                .filter(view -> view.id().equals(chat.getId()))
                .findFirst()
                .orElseThrow();
    }
}
