package com.trains.service;

/** A part of a trip: where to get on a train and where to get off. */
public record Leg(TrainRun run, int from, int to) {
}
