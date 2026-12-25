package com.entry.dto;

import java.util.List;

public record GuestsView(int newTickets, List<String> wrongLines) {
}
