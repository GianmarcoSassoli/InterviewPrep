package com.teamchat.controller;

import com.teamchat.dto.MessageView;
import com.teamchat.dto.NewMessage;
import com.teamchat.service.MessageService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class MessageController {

    private final MessageService messages;

    MessageController(MessageService messages) {
        this.messages = messages;
    }

    @GetMapping("/chats/{chatId}/messages")
    List<MessageView> conversation(@PathVariable Long chatId, @RequestParam Long me) {
        return messages.conversation(chatId, me);
    }

    @PostMapping("/chats/{chatId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    MessageView send(@PathVariable Long chatId, @RequestParam Long me, @RequestBody NewMessage request) {
        return messages.send(chatId, me, request.text());
    }

    @PostMapping("/chats/{chatId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void read(@PathVariable Long chatId, @RequestParam Long me) {
        messages.markAsRead(chatId, me);
    }

    @GetMapping("/messages")
    List<MessageView> search(@RequestParam Long me, @RequestParam String text) {
        return messages.search(me, text);
    }
}
