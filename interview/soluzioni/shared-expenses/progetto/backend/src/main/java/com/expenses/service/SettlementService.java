package com.expenses.service;

import com.expenses.dto.Transfer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import org.springframework.stereotype.Service;

@Service
public class SettlementService {

    private record Open(Integer person, int amount) {
    }

    /** The transfers that bring all the balances to zero: who owes most pays who gets most, and so on. */
    public List<Transfer> settle(Map<Integer, Integer> balances) {
        Comparator<Open> largestFirst =
                Comparator.comparingInt(Open::amount).reversed().thenComparing(Open::person);
        PriorityQueue<Open> owed = new PriorityQueue<>(largestFirst);
        PriorityQueue<Open> owing = new PriorityQueue<>(largestFirst);
        balances.forEach((person, balance) -> {
            if (balance > 0) {
                owed.add(new Open(person, balance));
            } else if (balance < 0) {
                owing.add(new Open(person, -balance));
            }
        });

        List<Transfer> transfers = new ArrayList<>();
        while (!owed.isEmpty() && !owing.isEmpty()) {
            Open to = owed.poll();
            Open from = owing.poll();
            int amount = Math.min(to.amount(), from.amount());
            transfers.add(new Transfer(from.person(), to.person(), amount));

            if (from.amount() > amount) {
                owing.add(new Open(from.person(), from.amount() - amount));
            }
            if (to.amount() > amount) {
                owed.add(new Open(to.person(), to.amount() - amount));
            }
        }
        return transfers;
    }
}
