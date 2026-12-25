package com.library.dto;

import com.library.model.Book;
import com.library.model.Loan;
import java.time.LocalDate;

/** A row of the Books page. The loan fields are null when the book is not on loan. */
public record BookView(
        Long id,
        String title,
        String author,
        String status,
        Long loanId,
        String borrower,
        LocalDate dueOn,
        int waiting) {

    public static BookView of(Book book, Loan loan, boolean reserved, int waiting) {
        String status = loan != null ? "ON_LOAN" : reserved ? "RESERVED" : "AVAILABLE";
        return new BookView(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                status,
                loan == null ? null : loan.getId(),
                loan == null ? null : loan.getMember().getName(),
                loan == null ? null : loan.getDueOn(),
                waiting);
    }
}
