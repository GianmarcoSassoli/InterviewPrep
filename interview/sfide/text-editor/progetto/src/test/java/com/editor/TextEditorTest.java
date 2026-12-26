package com.editor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TextEditorTest {

    private final TextEditor editor = new TextEditor();

    @Test
    void lettersGoWhereTheCursorIs() {
        editor.type("Hello");
        editor.moveTo(0);
        editor.type("> ");

        assertEquals("> Hello", editor.text());
        assertEquals(2, editor.cursor());
    }

    @Test
    void theCursorStaysInTheText() {
        editor.type("Hello");
        editor.moveTo(100);
        assertEquals(5, editor.cursor());

        editor.moveTo(-3);
        editor.backspace();
        assertEquals("Hello", editor.text());
    }

    @Test
    void backspaceRemovesTheLetterBefore() {
        editor.type("Hello");
        editor.moveTo(1);
        editor.backspace();

        assertEquals("ello", editor.text());
        assertEquals(0, editor.cursor());
    }

    @Test
    void aWordCanBeReplacedEverywhere() {
        editor.type("a red car and a red bus");

        assertEquals(2, editor.replaceAll("red", "yellow"));
        assertEquals("a yellow car and a yellow bus", editor.text());
        assertEquals(0, editor.replaceAll("green", "blue"));
    }

    @Test
    void theWordToReplaceCannotBeEmpty() {
        assertThrows(IllegalArgumentException.class, () -> editor.replaceAll("", "x"));
    }

    @Test
    void aChangeCanBeUndoneAndDoneAgain() {
        editor.type("Hello");
        editor.backspace();

        assertTrue(editor.undo());
        assertEquals("Hello", editor.text());
        assertTrue(editor.redo());
        assertEquals("Hell", editor.text());
    }

    @Test
    void aReplacementCanBeUndone() {
        editor.type("a red car");
        editor.replaceAll("red", "yellow");
        editor.undo();

        assertEquals("a red car", editor.text());
    }

    @Test
    void afterTypingThereIsNothingToDoAgain() {
        editor.type("Hello");
        editor.undo();
        editor.type("Bye");

        assertFalse(editor.redo());
        assertEquals("Bye", editor.text());
    }

    @Test
    void anEmptyEditorHasNothingToUndo() {
        assertFalse(editor.undo());
        assertFalse(editor.redo());
    }
}
