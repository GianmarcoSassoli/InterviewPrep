package com.drive.dto;

/** How much space all the files take, and how much there is. */
public record SpaceView(long usedBytes, long totalBytes) {
}
