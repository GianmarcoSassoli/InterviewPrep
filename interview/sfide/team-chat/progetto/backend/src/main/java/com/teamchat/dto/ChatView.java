package com.teamchat.dto;

/** A row of the list of chats, as one of its members sees it. */
public record ChatView(Long id, String name, String lastMessage, int unread, boolean mentioned) {
}
