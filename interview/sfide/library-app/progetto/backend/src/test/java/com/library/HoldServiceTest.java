package com.library;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.library.dto.HoldView;
import com.library.error.ConflictException;
import com.library.model.Hold;
import com.library.model.HoldStatus;
import com.library.service.HoldService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class HoldServiceTest extends LibraryTest {

    @Autowired HoldService service;

    @Test
    void anAvailableBookHasNoWaitingList() {
        assertThatThrownBy(() -> service.place(book.getId(), ben.getId()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void aMemberWaitsOnlyOnceForTheSameBook() {
        lentTo(anna);
        service.place(book.getId(), ben.getId());

        assertThatThrownBy(() -> service.place(book.getId(), ben.getId()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void positionsFollowTheOrderOfTheRequests() {
        lentTo(anna);
        waiting(carla, 1);
        waiting(ben, 5);

        assertThat(service.waitingList()).extracting(HoldView::memberName).containsExactly("Ben", "Carla");
        assertThat(service.waitingList()).extracting(HoldView::position).containsExactly(1, 2);
    }

    @Test
    void cancellingAWaitingHoldLeavesTheOthersInLine() {
        lentTo(anna);
        Hold first = waiting(ben, 5);
        Hold second = waiting(carla, 1);

        service.cancel(first.getId());

        assertThat(statusOf(first)).isEqualTo(HoldStatus.CANCELLED);
        assertThat(statusOf(second)).isEqualTo(HoldStatus.WAITING);
    }

    @Test
    void cancellingAReadyHoldPassesTheBookToTheNextMember() {
        Hold first = ready(ben, 5);
        Hold next = waiting(carla, 1);

        service.cancel(first.getId());

        assertThat(statusOf(first)).isEqualTo(HoldStatus.CANCELLED);
        assertThat(statusOf(next)).isEqualTo(HoldStatus.READY);
    }
}
