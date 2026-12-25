package com.delivery.dto;

import com.delivery.model.Position;

public record CourierView(Long id, String name, boolean busy, Position position) {
}
