package com.teamchat.service;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/** The last message each person has read in each chat. Kept in memory, like the rest of the data. */
@Component
public class ReadMarks {

    private final Map<Key, Long> lastRead = new ConcurrentHashMap<>();

    /** Zero when the person has never opened the chat. */
    public long lastRead(Long chatId, Long personId) {
        return lastRead.getOrDefault(new Key(chatId, personId), 0L);
    }

    public void mark(Long chatId, Long personId, Long messageId) {
        lastRead.put(new Key(chatId, personId), messageId);
    }

    /** A person in a chat. */
    private static final class Key {

        private final Long chatId;
        private final Long personId;

        Key(Long chatId, Long personId) {
            this.chatId = chatId;
            this.personId = personId;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof Key key
                    && Objects.equals(chatId, key.chatId)
                    && Objects.equals(personId, key.personId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(chatId, personId);
        }
    }
}
