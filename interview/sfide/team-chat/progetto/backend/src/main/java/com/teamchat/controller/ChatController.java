package com.teamchat.controller;

import com.teamchat.dto.ChatView;
import com.teamchat.dto.NewChat;
import com.teamchat.service.ChatService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** There is no login: every request says who is using the application, with "me". */
@RestController
@RequestMapping("/api/chats")
class ChatController {

    private final ChatService chats;

    ChatController(ChatService chats) {
        this.chats = chats;
    }

    @GetMapping
    List<ChatView> mine(@RequestParam Long me) {
        return chats.chatsOf(me);
    }

    @PostMapping
    ChatView writeTo(@RequestParam Long me, @RequestBody NewChat request) {
        return chats.directChat(me, request.personId());
    }
}
