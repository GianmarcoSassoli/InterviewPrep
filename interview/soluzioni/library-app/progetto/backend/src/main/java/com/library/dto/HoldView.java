package com.library.dto;

import com.library.model.Hold;
import com.library.model.HoldStatus;
import java.time.LocalDate;

/** A row of the Waiting list page. Position starts from 1 and is 0 once the book is ready. */
public record HoldView(
        Long id,
        Long bookId,
        String bookTitle,
        Long memberId,
        String memberName,
        int position,
        boolean ready,
        LocalDate pickupBy) {

    public static HoldView of(Hold hold, int position) {
        return new HoldView(
                hold.getId(),
                hold.getBook().getId(),
                hold.getBook().getTitle(),
                hold.getMember().getId(),
                hold.getMember().getName(),
                position,
                hold.getStatus() == HoldStatus.READY,
                hold.getPickupBy());
    }
}
