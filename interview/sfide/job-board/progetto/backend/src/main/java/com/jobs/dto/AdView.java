package com.jobs.dto;

import java.time.LocalDate;

public record AdView(
        Long id,
        String title,
        String company,
        int minSalary,
        int maxSalary,
        LocalDate publishedOn) {
}
