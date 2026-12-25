package com.library;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.library.error.ConflictException;
import com.library.model.Hold;
import com.library.model.HoldStatus;
import com.library.model.Loan;
import com.library.service.LoanService;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class LoanServiceTest extends LibraryTest {

    @Autowired LoanService service;

    @Test
    void aLoanLastsFourteenDays() {
        Loan loan = service.borrow(book.getId(), anna.getId());

        assertThat(loan.getDueOn()).isEqualTo(LocalDate.now().plusDays(14));
        assertThat(loan.getReturnedOn()).isNull();
    }

    @Test
    void aBookOnLoanCannotBeBorrowed() {
        lentTo(anna);

        assertThatThrownBy(() -> service.borrow(book.getId(), ben.getId()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void returningABookClosesTheLoan() {
        Loan loan = lentTo(anna);

        service.returnBook(loan.getId());

        assertThat(loans.findById(loan.getId()).orElseThrow().getReturnedOn()).isEqualTo(LocalDate.now());
    }

    @Test
    void aLoanCannotBeClosedTwice() {
        Loan loan = lentTo(anna);
        service.returnBook(loan.getId());

        assertThatThrownBy(() -> service.returnBook(loan.getId())).isInstanceOf(ConflictException.class);
    }

    @Test
    void aReturnedBookIsReadyForTheWaitingMember() {
        Loan loan = lentTo(anna);
        Hold hold = waiting(ben, 1);

        service.returnBook(loan.getId());

        Hold updated = holds.findById(hold.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(HoldStatus.READY);
        assertThat(updated.getPickupBy()).isEqualTo(LocalDate.now().plusDays(3));
    }

    @Test
    void aReturnedBookGoesToTheFirstMemberInLine() {
        Loan loan = lentTo(anna);
        Hold second = waiting(carla, 1);
        Hold first = waiting(ben, 5);

        service.returnBook(loan.getId());

        assertThat(statusOf(first)).isEqualTo(HoldStatus.READY);
        assertThat(statusOf(second)).isEqualTo(HoldStatus.WAITING);
    }

    @Test
    void aReservedBookCannotBeBorrowedByAnotherMember() {
        ready(ben, 2);

        assertThatThrownBy(() -> service.borrow(book.getId(), carla.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("reserved");
    }

    @Test
    void theMemberCanCollectTheReservedBook() {
        Hold hold = ready(ben, 2);

        Loan loan = service.borrow(book.getId(), ben.getId());

        assertThat(loan.getMember().getName()).isEqualTo("Ben");
        assertThat(statusOf(hold)).isEqualTo(HoldStatus.COLLECTED);
    }
}
