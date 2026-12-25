package com.teamchat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "chats")
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Null in a direct chat, which takes the name of the other person. */
    private String groupName;

    @ManyToMany(fetch = FetchType.EAGER)
    private List<Person> members = new ArrayList<>();

    /** When the last message was sent or, without messages, when the chat was created. */
    private Instant lastActivity = Instant.now();

    protected Chat() {
    }

    public static Chat group(String name, List<Person> members) {
        Chat chat = new Chat();
        chat.groupName = name;
        chat.members.addAll(members);
        return chat;
    }

    public static Chat direct(Person one, Person other) {
        return group(null, List.of(one, other));
    }

    public boolean isDirect() {
        return groupName == null;
    }

    public boolean hasMember(Long personId) {
        return members.stream().anyMatch(member -> member.getId().equals(personId));
    }

    /** What a member sees in the list. */
    public String nameFor(Person person) {
        if (!isDirect()) {
            return groupName;
        }
        return members.stream()
                .filter(member -> !member.getId().equals(person.getId()))
                .map(Person::getName)
                .findFirst()
                .orElse(person.getName());
    }

    public Long getId() {
        return id;
    }

    public Instant getLastActivity() {
        return lastActivity;
    }

    public void setLastActivity(Instant lastActivity) {
        this.lastActivity = lastActivity;
    }
}
