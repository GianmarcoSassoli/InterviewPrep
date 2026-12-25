package com.jobs.dto;

import java.util.List;

/** A page of ads. The first page is number 1. */
public record AdsPage(List<AdView> ads, int page, int pages) {
}
