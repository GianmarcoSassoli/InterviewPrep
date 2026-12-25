package com.expenses.dto;

import java.time.LocalDate;
import java.util.List;

public record NewExpense(
        String title, LocalDate day, int amount, Integer payerId, List<Integer> sharedBy) {
}
