package com.expenses.dto;

import java.util.List;

/** Everything about a trip. */
public record TripView(
        Integer id, String name, List<Member> members, List<ExpenseView> expenses, List<Transfer> transfers) {

    /** The balance is in cents: above zero the person gets money back, below zero they owe it. */
    public record Member(Integer id, String name, int balance) {
    }
}
