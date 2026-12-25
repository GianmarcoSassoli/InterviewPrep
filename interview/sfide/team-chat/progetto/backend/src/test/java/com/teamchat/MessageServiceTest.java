package com.teamchat;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamchat.dto.MessageView;
import com.teamchat.model.Chat;
import org.junit.jupiter.api.Test;

class MessageServiceTest extends ChatTest {

    @Test
    void aConversationStartsFromTheOldestMessage() {
        write(design, leo, "The new logo is ready");
        write(design, nina, "I will have a look");

        assertThat(messageService.conversation(design.getId(), nina.getId()))
                .extracting(MessageView::text)
                .containsExactly("The new logo is ready", "I will have a look");
    }

    @Test
    void searchNeedsAllTheWords() {
        write(design, leo, "The new logo is ready");
        write(design, leo, "The old logo was nicer");

        assertThat(messageService.search(nina.getId(), "ready LOGO"))
                .extracting(MessageView::text)
                .containsExactly("The new logo is ready");
    }

    @Test
    void searchDoesNotShowTheChatsOfOtherPeople() {
        Chat direct = chats.save(Chat.direct(leo, sara));
        write(direct, sara, "The party for Nina is on Friday");

        assertThat(messageService.search(nina.getId(), "party")).isEmpty();
    }
}
