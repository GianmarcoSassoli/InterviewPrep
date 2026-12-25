package com.teamchat.dto;

import com.teamchat.model.Message;
import java.time.Instant;

public record MessageView(Long id, Long chatId, Long senderId, String sender, String text, Instant sentAt) {

    public static MessageView of(Message message) {
        return new MessageView(
                message.getId(),
                message.getChat().getId(),
                message.getSender().getId(),
                message.getSender().getName(),
                message.getText(),
                message.getSentAt());
    }
}
