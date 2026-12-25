package com.rooms.service;

import com.rooms.model.Talk;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TalkPlanner {

    /** Chooses as many talks as possible for one room, without overlaps. */
    public List<Talk> choose(List<Talk> proposed) {
        List<Talk> candidates = proposed.stream().sorted(Comparator.comparing(Talk::getStartsAt)).toList();

        List<Talk> programme = new ArrayList<>();
        for (Talk talk : candidates) {
            if (programme.isEmpty() || !talk.getStartsAt().isBefore(programme.getLast().getEndsAt())) {
                programme.add(talk);
            }
        }
        return programme;
    }
}
