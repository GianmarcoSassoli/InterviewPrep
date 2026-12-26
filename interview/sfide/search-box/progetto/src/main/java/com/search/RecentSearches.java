package com.search;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The last things that each person has searched, the newest first. */
public class RecentSearches {

    private static final int MAX = 3;

    private final Map<String, Deque<String>> byPerson = new HashMap<>();

    public void add(String person, String text) {
        Deque<String> recent = byPerson.computeIfAbsent(person, p -> new ArrayDeque<>());
        recent.remove(text);
        recent.addFirst(text);
        if (recent.size() > MAX) {
            recent.removeLast();
        }
    }

    public List<String> of(String person) {
        return List.copyOf(byPerson.getOrDefault(person, new ArrayDeque<>()));
    }
}
