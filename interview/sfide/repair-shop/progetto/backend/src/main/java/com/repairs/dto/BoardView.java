package com.repairs.dto;

import java.util.List;

/** Everything there is to do in the shop. */
public record BoardView(
        List<JobView> waiting, List<JobView> repairing, List<JobView> checking, List<JobView> ready) {
}
