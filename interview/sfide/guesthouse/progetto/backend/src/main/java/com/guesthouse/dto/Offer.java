package com.guesthouse.dto;

/** A free room with the price of the whole stay, in cents. */
public record Offer(Long roomId, String room, int beds, int price) {
}
