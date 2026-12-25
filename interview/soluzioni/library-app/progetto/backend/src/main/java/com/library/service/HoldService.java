package com.library.service;

import com.library.dto.HoldView;
import com.library.error.ConflictException;
import com.library.error.NotFoundException;
import com.library.model.Book;
import com.library.model.Hold;
import com.library.model.HoldStatus;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.HoldRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HoldService {

    private static final Logger log = LoggerFactory.getLogger(HoldService.class);
    private static final int PICKUP_DAYS = 3;
    private static final Set<HoldStatus> ACTIVE = EnumSet.of(HoldStatus.WAITING, HoldStatus.READY);

    private final HoldRepository holds;
    private final BookRepository books;
    private final MemberRepository members;
    private final LoanRepository loans;

    public HoldService(
            HoldRepository holds, BookRepository books, MemberRepository members, LoanRepository loans) {
        this.holds = holds;
        this.books = books;
        this.members = members;
        this.loans = loans;
    }

    public List<HoldView> waitingList() {
        return holds.findByStatusInOrderByRequestedAtAsc(ACTIVE).stream()
                .map(hold -> HoldView.of(hold, positionOf(hold)))
                .toList();
    }

    @Transactional
    public Hold place(Long bookId, Long memberId) {
        Book book = books.findById(bookId).orElseThrow(() -> new NotFoundException("Book", bookId));
        Member member = members.findById(memberId).orElseThrow(() -> new NotFoundException("Member", memberId));

        boolean onLoan = loans.existsByBookIdAndReturnedOnIsNull(bookId);
        boolean reserved = holds.findByBookIdAndStatus(bookId, HoldStatus.READY).isPresent();
        if (!onLoan && !reserved) {
            throw new ConflictException("This book is available, there is no need to wait");
        }
        if (holds.existsByBookIdAndMemberIdAndStatusIn(bookId, memberId, ACTIVE)) {
            throw new ConflictException("This member is already waiting for this book");
        }
        return holds.save(new Hold(book, member, LocalDateTime.now()));
    }

    @Transactional
    public void cancel(Long holdId) {
        Hold hold = holds.findById(holdId).orElseThrow(() -> new NotFoundException("Hold", holdId));
        if (!ACTIVE.contains(hold.getStatus())) {
            throw new ConflictException("This hold is already closed");
        }

        boolean wasReady = hold.getStatus() == HoldStatus.READY;
        hold.setStatus(HoldStatus.CANCELLED);
        if (wasReady) {
            offerToNext(hold.getBook());
        }
    }

    /** Puts a book that is back in the library aside for the first member in line, if there is one. */
    public void offerToNext(Book book) {
        holds.findFirstByBookIdAndStatusOrderByRequestedAtAsc(book.getId(), HoldStatus.WAITING)
                .ifPresent(hold -> {
                    hold.setStatus(HoldStatus.READY);
                    hold.setPickupBy(LocalDate.now().plusDays(PICKUP_DAYS));
                    log.info("'{}' set aside for {}", book.getTitle(), hold.getMember().getName());
                });
    }

    private int positionOf(Hold hold) {
        if (hold.getStatus() != HoldStatus.WAITING) {
            return 0;
        }
        return 1 + holds.countByBookIdAndStatusAndRequestedAtBefore(
                hold.getBook().getId(), HoldStatus.WAITING, hold.getRequestedAt());
    }
}
