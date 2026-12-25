package com.library.service;

import com.library.error.ConflictException;
import com.library.error.NotFoundException;
import com.library.model.Book;
import com.library.model.Hold;
import com.library.model.HoldStatus;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.HoldRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private static final Logger log = LoggerFactory.getLogger(LoanService.class);
    private static final int LOAN_DAYS = 14;

    private final LoanRepository loans;
    private final BookRepository books;
    private final MemberRepository members;
    private final HoldRepository holds;
    private final HoldService holdService;

    public LoanService(
            LoanRepository loans,
            BookRepository books,
            MemberRepository members,
            HoldRepository holds,
            HoldService holdService) {
        this.loans = loans;
        this.books = books;
        this.members = members;
        this.holds = holds;
        this.holdService = holdService;
    }

    @Transactional
    public Loan borrow(Long bookId, Long memberId) {
        Book book = books.findById(bookId).orElseThrow(() -> new NotFoundException("Book", bookId));
        if (loans.existsByBookIdAndReturnedOnIsNull(bookId)) {
            throw new ConflictException("This book is already on loan");
        }

        Optional<Hold> reserved = holds.findByBookIdAndStatus(bookId, HoldStatus.READY);
        if (reserved.isPresent() && !reserved.get().getMember().getId().equals(memberId)) {
            throw new ConflictException("This book is reserved for another member");
        }

        Member member = members.findById(memberId).orElseThrow(() -> new NotFoundException("Member", memberId));
        reserved.ifPresent(hold -> hold.setStatus(HoldStatus.COLLECTED));

        LocalDate today = LocalDate.now();
        log.info("'{}' lent to {}", book.getTitle(), member.getName());
        return loans.save(new Loan(book, member, today, today.plusDays(LOAN_DAYS)));
    }

    @Transactional
    public Loan returnBook(Long loanId) {
        Loan loan = loans.findById(loanId).orElseThrow(() -> new NotFoundException("Loan", loanId));
        if (loan.getReturnedOn() != null) {
            throw new ConflictException("This loan is already closed");
        }

        loan.setReturnedOn(LocalDate.now());
        loans.save(loan);
        log.info("'{}' returned by {}", loan.getBook().getTitle(), loan.getMember().getName());

        holdService.offerToNext(loan.getBook());
        return loan;
    }
}
