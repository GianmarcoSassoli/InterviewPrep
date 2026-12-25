package com.auction.dto;

import java.time.Instant;

public record Activity(String lot, String member, Instant at) {
}
