package com.trains.dto;

import java.util.List;

public record TrainView(Long id, String name, List<String> stations) {
}
