package com.bank;

import static org.assertj.core.api.Assertions.assertThat;

import com.bank.dto.MovementView;
import org.junit.jupiter.api.Test;

class StatementTest extends BankTest {

    @Test
    void theNewestMovementComesFirst() {
        movement(TODAY.minusDays(200), "Phone", "-20.00");

        assertThat(accounts.statement(account))
                .extracting(MovementView::description)
                .containsExactly("Phone", "Salary");
    }

    @Test
    void everyMovementHasTheBalanceOfThatMoment() {
        movement(TODAY.minusDays(200), "Phone", "-20.00");
        movement(TODAY.minusDays(100), "Gift", "50.00");

        assertThat(accounts.statement(account))
                .extracting(movement -> movement.balance().intValue())
                .containsExactly(1030, 980, 1000);
    }
}
