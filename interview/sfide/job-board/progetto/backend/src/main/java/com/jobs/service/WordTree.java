package com.jobs.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Keeps the words letter by letter, to find quickly those that start in the same way. */
public class WordTree {

    private final Node root = new Node();

    public void add(String word) {
        Node node = root;
        for (char letter : word.toLowerCase().toCharArray()) {
            node = node.next.computeIfAbsent(letter, key -> new Node());
        }
        node.endOfWord = true;
    }

    /** All the words with this beginning, in alphabetical order. */
    public List<String> startingWith(String beginning) {
        String start = beginning.toLowerCase();
        Node node = root;
        for (char letter : start.toCharArray()) {
            node = node.next.get(letter);
            if (node == null) {
                return List.of();
            }
        }
        List<String> found = new ArrayList<>();
        collect(node, start, found);
        return found;
    }

    private void collect(Node node, String word, List<String> found) {
        if (node.endOfWord) {
            found.add(word);
            return;
        }
        node.next.forEach((letter, child) -> collect(child, word + letter, found));
    }

    private static class Node {
        private final Map<Character, Node> next = new TreeMap<>();
        private boolean endOfWord;
    }
}
