package com.entry.dto;

import java.util.List;

/** The shows of a night and who is on stage, null if there is nobody. */
public record ProgrammeView(List<ShowView> shows, ShowView onStage) {
}
