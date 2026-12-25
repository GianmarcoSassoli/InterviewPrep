package com.teamchat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.regex.Pattern;

@Entity
@Table(name = "messages")
public class Message {

    /** Grows with every message, so it also tells which one came first. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Chat chat;

    @ManyToOne(optional = false)
    private Person sender;

    private String text;
    private Instant sentAt;

    protected Message() {
    }

    public Message(Chat chat, Person sender, String text, Instant sentAt) {
        this.chat = chat;
        this.sender = sender;
        this.text = text;
        this.sentAt = sentAt;
    }

    /** Whether the text calls a person by name, for example "@Nina can you check?". */
    public boolean mentions(Person person) {
        return Pattern.compile("@" + person.getName() + "\\b").matcher(text).find();
    }

    public Long getId() {
        return id;
    }

    public Chat getChat() {
        return chat;
    }

    public Person getSender() {
        return sender;
    }

    public String getText() {
        return text;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
