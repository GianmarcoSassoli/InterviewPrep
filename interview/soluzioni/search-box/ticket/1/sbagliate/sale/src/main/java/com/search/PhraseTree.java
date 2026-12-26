package com.search;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Finds quickly the best phrases that begin with some letters. There is a node for every beginning,
 * and each node already knows its best phrases.
 */
public class PhraseTree {

    private static final int MAX = 5;
    private static final Comparator<Phrase> BEST_FIRST =
            Comparator.comparing(Phrase::popularity).reversed().thenComparing(Phrase::text);

    private static class Node {
        private final Map<Character, Node> children = new HashMap<>();
        private Phrase phrase;
        private List<Phrase> best = new ArrayList<>();
    }

    private final Node root = new Node();

    /** Adds a phrase, or gives it a new place if it is already there. */
    public void put(Phrase phrase) {
        List<Node> path = pathTo(phrase.key());
        path.getLast().phrase = phrase;
        for (Node node : path) {
            if (!node.best.contains(phrase)) {
                node.best.add(phrase);
                node.best.sort(BEST_FIRST);
            }
            if (node.best.size() > MAX) {
                node.best.removeLast();
            }
        }
    }

    public void remove(Phrase phrase) {
        List<Node> path = pathTo(phrase.key());
        path.getLast().phrase = null;
        refresh(path);
    }

    /** At most five phrases, the best one first. */
    public List<Phrase> best(String beginning) {
        Node node = root;
        for (char letter : beginning.toCharArray()) {
            node = node.children.get(letter);
            if (node == null) {
                return List.of();
            }
        }
        return List.copyOf(node.best);
    }

    /** All the nodes from the root to the last letter. */
    private List<Node> pathTo(String key) {
        List<Node> path = new ArrayList<>(List.of(root));
        for (char letter : key.toCharArray()) {
            path.add(path.getLast().children.computeIfAbsent(letter, l -> new Node()));
        }
        return path;
    }

    /** Chooses the best phrases again, from the last node to the root. */
    private void refresh(List<Node> path) {
        for (Node node : path.reversed()) {
            Stream<Phrase> ofChildren = node.children.values().stream().flatMap(c -> c.best.stream());
            node.best = Stream.concat(Stream.ofNullable(node.phrase), ofChildren)
                    .sorted(BEST_FIRST)
                    .limit(MAX)
                    .collect(Collectors.toCollection(ArrayList::new));
        }
    }
}
