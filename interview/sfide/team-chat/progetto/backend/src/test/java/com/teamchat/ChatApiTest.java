package com.teamchat;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class ChatApiTest extends ChatTest {

    @Autowired MockMvc api;

    @Test
    void aMessageAppearsInTheConversation() throws Exception {
        api.perform(post("/api/chats/{id}/messages", design.getId())
                        .param("me", nina.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"Hello everybody\"}"))
                .andExpect(status().isCreated());

        api.perform(get("/api/chats/{id}/messages", design.getId()).param("me", leo.getId().toString()))
                .andExpect(jsonPath("$[0].sender").value("Nina"))
                .andExpect(jsonPath("$[0].text").value("Hello everybody"));
    }

    @Test
    void anEmptyMessageIsRefused() throws Exception {
        api.perform(post("/api/chats/{id}/messages", design.getId())
                        .param("me", nina.getId().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\": \"  \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void thoseWhoAreNotInTheChatCannotReadIt() throws Exception {
        api.perform(get("/api/chats/{id}/messages", design.getId()).param("me", sara.getId().toString()))
                .andExpect(status().isNotFound());
    }
}
