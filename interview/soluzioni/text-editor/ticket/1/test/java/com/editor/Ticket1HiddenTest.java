package com.editor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class Ticket1HiddenTest {

    private final TextEditor editor = new TextEditor();

    private void typeSlowly(String text) {
        for (char letter : text.toCharArray()) {
            editor.type(String.valueOf(letter));
        }
    }

    @Test
    void lettersInAnotherPlaceAreAnotherChange() {
        typeSlowly("Hello");
        editor.moveTo(0);
        typeSlowly("Oh ");
        editor.undo();
        assertEquals("Hello", editor.text());
        editor.redo();
        assertEquals("Oh Hello", editor.text());
        editor.undo();
        editor.undo();
        assertEquals("", editor.text());
    }

    @Test
    void lettersInARowAreOneChange() {
        typeSlowly("Hello");
        editor.backspace();
        typeSlowly("p me");
        assertEquals("Hellp me", editor.text());
        editor.undo();
        assertEquals("Hell", editor.text());
        editor.undo();
        assertEquals("Hello", editor.text());
        editor.undo();
        assertEquals("", editor.text());
        assertFalse(editor.undo());
    }

    @Test
    void aReplacementIsOneChange() {
        editor.type("red red red");
        editor.replaceAll("red", "green");
        editor.undo();
        assertEquals("red red red", editor.text());
        assertTrue(editor.redo());
        assertEquals("green green green", editor.text());
        editor.undo();
        editor.undo();
        assertEquals("", editor.text());
    }

    @Test
    void anyNewChangeForgetsWhatWasUndone() {
        editor.type("one two");
        editor.replaceAll("two", "three");
        editor.undo();
        editor.backspace();
        assertFalse(editor.redo());
        assertEquals("one tw", editor.text());

        editor.undo();
        editor.replaceAll("one", "1");
        assertFalse(editor.redo());
        assertEquals("1 two", editor.text());
    }
}
