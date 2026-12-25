package com.jobs.dto;

import com.jobs.model.Stage;

public record ApplicationView(Long id, String candidate, Stage stage) {
}
