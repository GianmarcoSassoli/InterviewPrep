package com.expenses;

import static org.assertj.core.api.Assertions.assertThat;

import com.expenses.dto.Transfer;
import com.expenses.service.SettlementService;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SettlementServiceTest {

    private final SettlementService settlement = new SettlementService();

    @Test
    void whenEverybodyIsEvenThereIsNothingToDo() {
        assertThat(settlement.settle(Map.of(1, 0, 2, 0))).isEmpty();
    }

    @Test
    void aPersonCanPayMoreThanOne() {
        assertThat(settlement.settle(Map.of(1, -900, 2, 500, 3, 400)))
                .containsExactly(new Transfer(1, 2, 500), new Transfer(1, 3, 400));
    }

    @Test
    void aPersonCanBePaidByMoreThanOne() {
        assertThat(settlement.settle(Map.of(1, 900, 2, -500, 3, -400)))
                .containsExactly(new Transfer(2, 1, 500), new Transfer(3, 1, 400));
    }

    @Test
    void afterTheTransfersEverybodyIsEven() {
        Map<Integer, Integer> balances = new HashMap<>(Map.of(1, 7350, 2, -4120, 3, 1280, 4, -2960, 5, -1550));

        for (Transfer transfer : settlement.settle(balances)) {
            balances.merge(transfer.fromId(), transfer.amount(), Integer::sum);
            balances.merge(transfer.toId(), -transfer.amount(), Integer::sum);
        }

        assertThat(balances.values()).containsOnly(0);
    }
}
