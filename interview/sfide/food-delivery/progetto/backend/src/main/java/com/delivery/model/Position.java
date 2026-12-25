package com.delivery.model;

import jakarta.persistence.Embeddable;

/** A crossing of the town: x goes to the right, y goes down. */
@Embeddable
public record Position(int x, int y) {
}
