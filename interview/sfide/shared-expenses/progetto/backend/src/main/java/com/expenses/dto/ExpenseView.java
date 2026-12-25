package com.expenses.dto;

import java.time.LocalDate;
import java.util.List;

public record ExpenseView(
        Integer id, String title, LocalDate day, int amount, String payer, List<String> sharedBy) {
}
