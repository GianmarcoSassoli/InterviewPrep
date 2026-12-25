package com.teamchat;

import static org.assertj.core.api.Assertions.assertThat;

import com.teamchat.dto.ChatView;
import com.teamchat.model.Chat;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChatServiceTest extends ChatTest {

    @Test
    void theNumberCountsTheMessagesOfTheOthers() {
        write(design, leo, "The new logo is ready");
        write(design, nina, "I will have a look");
        write(design, leonard, "Me too");

        assertThat(seenBy(nina, design).unread()).isEqualTo(2);
    }

    @Test
    void openingAChatClearsTheNumber() {
        write(design, leo, "The new logo is ready");

        read(design, nina);

        assertThat(seenBy(nina, design).unread()).isZero();
    }

    @Test
    void afterOpeningAChatOnlyNewMessagesCount() {
        write(design, leo, "The new logo is ready");
        read(design, nina);
        write(design, leo, "And the icons too");

        assertThat(seenBy(nina, design).unread()).isEqualTo(1);
    }

    @Test
    void openingAChatDoesNotClearTheNumberOfTheOthers() {
        write(design, leo, "The new logo is ready");

        read(design, nina);

        assertThat(seenBy(leonard, design).unread()).isEqualTo(1);
    }

    @Test
    void writingToSomebodyForTheFirstTimeCreatesTheChat() {
        ChatView chat = chatService.directChat(nina.getId(), sara.getId());

        assertThat(chat.name()).isEqualTo("Sara");
        assertThat(chatService.chatsOf(sara.getId())).extracting(ChatView::name).containsExactly("Nina");
    }

    @Test
    void twoPeopleHaveOnlyOneDirectChat() {
        Chat existing = chats.save(Chat.direct(nina, sara));

        ChatView chat = chatService.directChat(sara.getId(), nina.getId());

        assertThat(chat.id()).isEqualTo(existing.getId());
        assertThat(chatService.chatsOf(sara.getId())).hasSize(1);
    }

    @Test
    void theChatWithTheLatestMessageComesFirst() {
        Chat direct = chats.save(Chat.direct(nina, leo));
        write(direct, leo, "Are you coming to lunch?");
        write(design, leonard, "The meeting is at three");

        List<ChatView> list = chatService.chatsOf(nina.getId());

        assertThat(list).extracting(ChatView::name).containsExactly("Design", "Leo");
        assertThat(list.getFirst().lastMessage()).isEqualTo("The meeting is at three");
    }

    @Test
    void aMentionReachesThePersonNamed() {
        write(design, nina, "Great work @Leo!");

        assertThat(seenBy(leo, design).mentioned()).isTrue();
        assertThat(seenBy(leonard, design).mentioned()).isFalse();
    }

    @Test
    void aMentionDoesNotReachAnybodyElse() {
        write(design, nina, "@Leonard can you send me the file?");

        assertThat(seenBy(leonard, design).mentioned()).isTrue();
        assertThat(seenBy(leo, design).mentioned()).isFalse();
    }
}
