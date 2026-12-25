package com.expenses.dto;

/** How much a person has to give to another, in cents. */
public record Transfer(Integer fromId, Integer toId, int amount) {
}
