package com.search;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** What the website uses. */
public class SearchBox {

    private final Map<String, Phrase> phrases = new HashMap<>();
    private final PhraseTree tree = new PhraseTree();
    private final ForbiddenPhrases forbidden = new ForbiddenPhrases();
    private final RecentSearches recent = new RecentSearches();

    /** A person has searched something. */
    public void searched(String person, String text) {
        if (text.isBlank()) {
            return;
        }
        recent.add(person, text);
        if (forbidden.contains(text)) {
            return;
        }
        String key = TextKey.of(text);
        Phrase old = phrases.get(key);
        Phrase phrase = new Phrase(key, text.strip());
        if (old != null) {
            old.people().forEach(phrase::searchedBy);
        }
        phrases.put(key, phrase);
        phrase.searchedBy(person);
        tree.put(phrase);
    }

    /** What to show under the box while somebody types. */
    public List<String> suggestions(String typed) {
        return tree.best(TextKey.of(typed)).stream().map(Phrase::text).toList();
    }

    /** The staff removes a phrase from the suggestions. */
    public void forbid(String text) {
        forbidden.add(text);
        Phrase phrase = phrases.remove(TextKey.of(text));
        if (phrase != null) {
            tree.remove(phrase);
        }
    }

    public List<String> recentOf(String person) {
        return recent.of(person);
    }
}
