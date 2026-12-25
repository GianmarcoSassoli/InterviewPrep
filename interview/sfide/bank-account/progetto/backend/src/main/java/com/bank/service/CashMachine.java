package com.bank.service;

import java.util.ArrayList;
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
        List<Integer> notes = new ArrayList<>();
        int left = amount;
        for (int note : NOTES) {
            while (left >= note) {
                notes.add(note);
                left -= note;
            }
        }
        return left == 0 ? notes : List.of();
    }
}
