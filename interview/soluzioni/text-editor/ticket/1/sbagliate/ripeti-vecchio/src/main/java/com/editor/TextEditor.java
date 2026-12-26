package com.editor;

import java.util.ArrayDeque;
import java.util.Deque;

/** A text with a cursor. Every change can be undone and done again. */
public class TextEditor {

    /** At this position some text was removed and some other text was added. */
    private record Change(int position, String removed, String added) {

        int end() {
            return position + added.length();
        }

        boolean isTyping() {
            return removed.isEmpty();
        }

        Change reversed() {
            return new Change(position, added, removed);
        }

        /** Letters typed one after the other are a single change. */
        boolean continuesWith(Change next) {
            return isTyping() && next.isTyping() && next.position() == end();
        }

        Change joinedWith(Change next) {
            return new Change(position, "", added + next.added());
        }
    }

    private final StringBuilder text = new StringBuilder();
    private final Deque<Change> done = new ArrayDeque<>();
    private final Deque<Change> undone = new ArrayDeque<>();
    private int cursor = 0;

    public String text() {
        return text.toString();
    }

    public int cursor() {
        return cursor;
    }

    public void moveTo(int position) {
        cursor = Math.clamp(position, 0, text.length());
    }

    /** Adds one or more letters where the cursor is. */
    public void type(String letters) {
        if (!letters.isEmpty()) {
            perform(new Change(cursor, "", letters));
            undone.clear();
        }
    }

    /** Removes the letter before the cursor. */
    public void backspace() {
        if (cursor > 0) {
            perform(new Change(cursor - 1, text.substring(cursor - 1, cursor), ""));
        }
    }

    /** Replaces a word everywhere and tells how many times it was there. */
    public int replaceAll(String word, String other) {
        if (word.isEmpty()) {
            throw new IllegalArgumentException("There is no word to replace");
        }
        String before = text();
        int count = 0;
        for (int at = before.indexOf(word); at >= 0; at = before.indexOf(word, at + word.length())) {
            count++;
        }
        if (count > 0) {
            perform(new Change(0, before, before.replace(word, other)));
        }
        return count;
    }

    /** Takes back the last change. Returns false if there is nothing to take back. */
    public boolean undo() {
        if (done.isEmpty()) {
            return false;
        }
        Change last = done.pop();
        apply(last.reversed());
        undone.push(last);
        return true;
    }

    /** Does again the last change that was taken back. */
    public boolean redo() {
        if (undone.isEmpty()) {
            return false;
        }
        Change next = undone.pop();
        apply(next);
        done.push(next);
        return true;
    }

    private void perform(Change change) {
        apply(change);
        Change last = done.peek();
        if (last != null && last.continuesWith(change)) {
            done.pop();
            done.push(last.joinedWith(change));
        } else {
            done.push(change);
        }
    }

    private void apply(Change change) {
        text.replace(change.position(), change.position() + change.removed().length(), change.added());
        cursor = change.end();
    }
}
