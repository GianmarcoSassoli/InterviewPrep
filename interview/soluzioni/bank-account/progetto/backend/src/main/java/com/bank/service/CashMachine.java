package com.bank.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

/** Decides which notes to give. */
@Component
public class CashMachine {

    private static final int[] NOTES = {50, 20};

    /** As few notes as possible, the largest first. The list is empty if there is no way. */
    public List<Integer> notesFor(int amount) {
        if (amount <= 0) {
            return List.of();
        }
        // fewest[money] is how many notes it takes, last[money] is one of them.
        int[] fewest = new int[amount + 1];
        int[] last = new int[amount + 1];
        for (int money = 1; money <= amount; money++) {
            fewest[money] = Integer.MAX_VALUE;
            for (int note : NOTES) {
                if (note <= money && fewest[money - note] < fewest[money] - 1) {
                    fewest[money] = fewest[money - note] + 1;
                    last[money] = note;
                }
            }
        }
        List<Integer> notes = new ArrayList<>();
        for (int money = amount; money > 0; money -= last[money]) {
            if (last[money] == 0) {
                return List.of();
            }
            notes.add(last[money]);
        }
        notes.sort(Comparator.reverseOrder());
        return notes;
    }
}
