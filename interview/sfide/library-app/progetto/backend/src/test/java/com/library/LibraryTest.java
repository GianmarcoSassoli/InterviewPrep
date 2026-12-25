package com.library;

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
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Starts the application on an empty database with one book and three members. */
@SpringBootTest(properties = "library.sample-data=false")
abstract class LibraryTest {

    @Autowired BookRepository books;
    @Autowired MemberRepository members;
    @Autowired LoanRepository loans;
    @Autowired HoldRepository holds;

    Book book;
    Member anna;
    Member ben;
    Member carla;

    @BeforeEach
    void emptyLibrary() {
        holds.deleteAll();
        loans.deleteAll();
        books.deleteAll();
        members.deleteAll();

        book = books.save(new Book("Persuasion", "Jane Austen"));
        anna = members.save(new Member(30101L, "Anna"));
        ben = members.save(new Member(30102L, "Ben"));
        carla = members.save(new Member(30103L, "Carla"));
    }

    Loan lentTo(Member member) {
        LocalDate today = LocalDate.now();
        return loans.save(new Loan(book, member, today, today.plusDays(14)));
    }

    Hold waiting(Member member, int daysAgo) {
        return holds.save(new Hold(book, member, LocalDateTime.now().minusDays(daysAgo)));
    }

    Hold ready(Member member, int daysAgo) {
        Hold hold = new Hold(book, member, LocalDateTime.now().minusDays(daysAgo));
        hold.setStatus(HoldStatus.READY);
        hold.setPickupBy(LocalDate.now().plusDays(3));
        return holds.save(hold);
    }

    HoldStatus statusOf(Hold hold) {
        return holds.findById(hold.getId()).orElseThrow().getStatus();
    }
}
