package org.example.Dialogue;


import org.example.States.DialogueType;
import org.example.States.SpriteStates;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DialogueManagerTest {

    @Test
    void startDialogue_setsActiveAndFirstLine() {
        DialogueLine line1 = new DialogueLine(
                "Shuichi Saihara",
                SpriteStates.STILL,
                "anyways",
                DialogueType.NORMAL
        );

        DialogueLine line2 = new DialogueLine(
                "Nagito Komaeda",
                SpriteStates.HAPPY,
                "whatevs",
                DialogueType.NORMAL
        );

        DialogueScene scene = new DialogueScene(
                "intro",
                "start",
                "end",
                List.of(line1, line2)
        );

        DialogueManager manager = new DialogueManager();

        manager.startDialogue(scene);

        assertTrue(manager.isActive());
        assertEquals(0, manager.getCurrentIndex());
        assertEquals(line1, manager.getCurrentLine());
        assertEquals(scene, manager.getActiveScene());
    }

    @Test
    void nextLineMovesToNextLine() {
        DialogueLine line1 = new DialogueLine("A", SpriteStates.STILL, "First", DialogueType.NORMAL);
        DialogueLine line2 = new DialogueLine("B", SpriteStates.HAPPY, "Second", DialogueType.NORMAL);

        DialogueScene scene = new DialogueScene("test", "start", "end", List.of(line1, line2));

        DialogueManager manager = new DialogueManager();
        manager.startDialogue(scene);

        manager.nextLine();

        assertTrue(manager.isActive());
        assertEquals(1, manager.getCurrentIndex());
        assertEquals(line2, manager.getCurrentLine());
    }

    @Test
    void nextLineAfterLastLineEndsDialogue() {
        DialogueLine line = new DialogueLine("A", SpriteStates.STILL, "Only line", DialogueType.NORMAL);
        DialogueScene scene = new DialogueScene("test", "start", "end", List.of(line));

        DialogueManager manager = new DialogueManager();
        manager.startDialogue(scene);

        manager.nextLine();

        assertFalse(manager.isActive());
        assertNull(manager.getCurrentLine());
        assertEquals(0, manager.getCurrentIndex());
    }

    @Test
    void startDialogue_withEmptyScene() {
        DialogueScene scene = new DialogueScene("empty", "start", "end", List.of());

        DialogueManager manager = new DialogueManager();
        manager.startDialogue(scene);

        assertFalse(manager.isActive());
        assertNull(manager.getCurrentLine());
    }
}