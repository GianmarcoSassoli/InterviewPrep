package com.library;

import com.library.model.Book;
import com.library.model.Hold;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.HoldRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Fills the in-memory database every time the application starts. */
@Component
@ConditionalOnProperty("library.sample-data")
class SampleData implements CommandLineRunner {

    private final BookRepository books;
    private final MemberRepository members;
    private final LoanRepository loans;
    private final HoldRepository holds;

    SampleData(BookRepository books, MemberRepository members, LoanRepository loans, HoldRepository holds) {
        this.books = books;
        this.members = members;
        this.loans = loans;
        this.holds = holds;
    }

    @Override
    public void run(String... args) {
        Member elena = members.save(new Member(20417L, "Elena Fabbri"));
        Member omar = members.save(new Member(20533L, "Omar Haddad"));
        Member priya = members.save(new Member(20688L, "Priya Nair"));
        Member tom = members.save(new Member(20702L, "Tom Weaver"));

        books.save(new Book("Bleak House", "Charles Dickens"));
        books.save(new Book("Middlemarch", "George Eliot"));
        Book emma = books.save(new Book("Emma", "Jane Austen"));
        Book dracula = books.save(new Book("Dracula", "Bram Stoker"));
        Book frankenstein = books.save(new Book("Frankenstein", "Mary Shelley"));
        books.save(new Book("The Time Machine", "H. G. Wells"));

        lend(emma, tom, 6);
        lend(dracula, elena, 11);
        lend(frankenstein, omar, 3);

        LocalDateTime now = LocalDateTime.now();
        holds.save(new Hold(emma, priya, now.minusDays(4)));
        holds.save(new Hold(emma, omar, now.minusDays(2)));
        holds.save(new Hold(emma, elena, now.minusDays(1)));
        holds.save(new Hold(dracula, tom, now.minusDays(3)));
    }

    private void lend(Book book, Member member, int daysAgo) {
        LocalDate start = LocalDate.now().minusDays(daysAgo);
        loans.save(new Loan(book, member, start, start.plusDays(14)));
    }
}
