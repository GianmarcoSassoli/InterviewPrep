package com.teamchat;

import com.teamchat.model.Chat;
import com.teamchat.model.Message;
import com.teamchat.model.Person;
import com.teamchat.repository.ChatRepository;
import com.teamchat.repository.MessageRepository;
import com.teamchat.repository.PersonRepository;
import com.teamchat.service.ReadMarks;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("chat.sample-data")
class SampleData implements CommandLineRunner {

    private final PersonRepository people;
    private final ChatRepository chats;
    private final MessageRepository messages;
    private final ReadMarks marks;

    SampleData(
            PersonRepository people, ChatRepository chats, MessageRepository messages, ReadMarks marks) {
        this.people = people;
        this.chats = chats;
        this.messages = messages;
        this.marks = marks;
    }

    @Override
    public void run(String... args) {
        Person nina = people.save(new Person("Nina"));
        Person omar = people.save(new Person("Omar"));
        Person leo = people.save(new Person("Leo"));
        Person leonard = people.save(new Person("Leonard"));
        Person sara = people.save(new Person("Sara"));

        Chat office = chats.save(Chat.group("Office", List.of(nina, omar, leo, leonard, sara)));
        write(office, sara, 300, "The coffee machine is back!");
        write(office, omar, 290, "Finally. Thank you Sara");
        read(office, nina, write(office, nina, 280, "Best news of the week"));
        read(office, leo, write(office, sara, 95, "@Leonard your parcel is at the front desk"));

        Chat withSara = chats.save(Chat.direct(nina, sara));
        write(withSara, nina, 200, "Did you book the room for Friday?");
        read(withSara, nina, write(withSara, sara, 190, "Yes, the big one on the second floor"));

        Chat design = chats.save(Chat.group("Design", List.of(nina, omar, leo)));
        read(design, nina, write(design, nina, 120, "The new home page is ready for a look"));
        write(design, leo, 60, "I like it, the old one was too crowded");
        write(design, omar, 45, "@Nina can you make the title smaller?");

        Chat withOmar = chats.save(Chat.direct(nina, omar));
        read(withOmar, nina, write(withOmar, nina, 150, "Lunch at one?"));
        write(withOmar, omar, 20, "Make it half past, I am in a meeting");
    }

    private Message write(Chat chat, Person sender, int minutesAgo, String text) {
        Instant sentAt = Instant.now().minus(Duration.ofMinutes(minutesAgo));
        chat.setLastActivity(sentAt);
        chats.save(chat);
        return messages.save(new Message(chat, sender, text, sentAt));
    }

    private void read(Chat chat, Person person, Message last) {
        marks.mark(chat.getId(), person.getId(), last.getId());
    }
}
