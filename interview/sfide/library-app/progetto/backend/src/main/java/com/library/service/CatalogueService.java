package com.library.service;

import com.library.dto.BookView;
import com.library.model.Book;
import com.library.model.HoldStatus;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.HoldRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CatalogueService {

    private final BookRepository books;
    private final MemberRepository members;
    private final LoanRepository loans;
    private final HoldRepository holds;

    public CatalogueService(
            BookRepository books, MemberRepository members, LoanRepository loans, HoldRepository holds) {
        this.books = books;
        this.members = members;
        this.loans = loans;
        this.holds = holds;
    }

    public List<BookView> books() {
        return books.findAllByOrderByTitleAsc().stream().map(this::view).toList();
    }

    public List<Member> members() {
        return members.findAllByOrderByNameAsc();
    }

    private BookView view(Book book) {
        Loan loan = loans.findByBookIdAndReturnedOnIsNull(book.getId()).orElse(null);
        boolean reserved = holds.findByBookIdAndStatus(book.getId(), HoldStatus.READY).isPresent();
        int waiting = holds.countByBookIdAndStatus(book.getId(), HoldStatus.WAITING);
        return BookView.of(book, loan, reserved, waiting);
    }
}
