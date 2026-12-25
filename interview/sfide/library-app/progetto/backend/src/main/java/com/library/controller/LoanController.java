package com.library.controller;

import com.library.dto.BookRequest;
import com.library.model.Loan;
import com.library.service.LoanService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
class LoanController {

    private final LoanService loans;

    LoanController(LoanService loans) {
        this.loans = loans;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    Loan borrow(@RequestBody BookRequest request) {
        return loans.borrow(request.bookId(), request.memberId());
    }

    @PostMapping("/{id}/return")
    Loan returnBook(@PathVariable Long id) {
        return loans.returnBook(id);
    }
}
