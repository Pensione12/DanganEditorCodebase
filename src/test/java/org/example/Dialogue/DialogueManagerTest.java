package org.example.Dialogue;


import com.google.gson.Gson;
import org.example.Map.Characters.Player;
import org.example.Map.Interaction;
import org.example.States.DialogueType;
import org.example.World.GameWorld;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DialogueManagerTest {

    @Test
    void dialogueAwardsCatalogItemOnlyOnCompletion() {
        var player = new Player(16, 16, 0, 0, Map.of(), "Nagito");
        var world = new GameWorld(player);
        var dialogue = world.getDialogueManager();
        var scene = new Gson().fromJson("""
                {
                  "id": "reward",
                  "lines": [{"speaker": "Nagito", "poseId": "happy", "text": "Here is your key.", "type": "NORMAL"}],
                  "rewardItemId": "key_dorm"
                }
                """, DialogueScene.class);

        assertEquals("happy", scene.getLines().getFirst().getPoseId());
        dialogue.startDialogue(scene);
        dialogue.endDialogue();
        assertTrue(player.getInventory().isEmpty());

        dialogue.startDialogue(scene);
        dialogue.nextLine();
        assertEquals(List.of(world.findItem("key_dorm")), player.getInventory());

        dialogue.startDialogue(scene);
        dialogue.nextLine();
        assertEquals(1, player.getInventory().size());
    }

    @Test
    void startDialogue_setsActiveAndFirstLine() {
        DialogueLine line1 = new DialogueLine(
                "Shuichi Saihara",
                "neutral",
                "anyways",
                DialogueType.NORMAL
        );

        DialogueLine line2 = new DialogueLine(
                "Nagito Komaeda",
                "happy",
                "whatevs",
                DialogueType.NORMAL
        );

        DialogueScene scene = new DialogueScene(
                "intro",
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
        DialogueLine line1 = new DialogueLine("A", "neutral", "First", DialogueType.NORMAL);
        DialogueLine line2 = new DialogueLine("B", "happy", "Second", DialogueType.NORMAL);

        DialogueScene scene = new DialogueScene("test", List.of(line1, line2));

        DialogueManager manager = new DialogueManager();
        manager.startDialogue(scene);

        manager.nextLine();

        assertTrue(manager.isActive());
        assertEquals(1, manager.getCurrentIndex());
        assertEquals(line2, manager.getCurrentLine());
    }

    @Test
    void nextLineAfterLastLineEndsDialogue() {
        DialogueLine line = new DialogueLine("A", "neutral", "Only line", DialogueType.NORMAL);
        DialogueScene scene = new DialogueScene("test", List.of(line));

        DialogueManager manager = new DialogueManager();
        manager.startDialogue(scene);

        manager.nextLine();

        assertFalse(manager.isActive());
        assertNull(manager.getCurrentLine());
        assertEquals(0, manager.getCurrentIndex());
    }

    @Test
    void validatorReportsLocationAndTargetForInvalidGiftChoice() {
        var scene = new Gson().fromJson("""
                {"id":"broken","lines":[
                    null,
                    {"id":"offer","choice":{"options":[
                        {"text":"Yes","nextLineId":"missing","gift":{"recipient":"","reactionLines":{"LOVES":"another_missing"}}}
                    ]}}
                ]}
                """, DialogueScene.class);

        assertEquals(List.of(
                "Line 1 is null",
                "Line 2 (offer), option 1 points to a missing or ambiguous line: missing",
                "Line 2 (offer), option 1 has no gift recipient",
                "Line 2 (offer), option 1 (LOVES) points to a missing or ambiguous line: another_missing"
        ), DialogueValidator.validate(scene));
    }

    @Test
    void malformedDialogueDoesNotCompleteItsInteraction() {
        var player = new Player(16, 16, 0, 0, Map.of(), "Nagito");
        var world = new GameWorld(player);
        var interaction = new Interaction(player, world);
        var invalid = new Gson().fromJson("""
                {"id":"broken","lines":[{"text":"Wait","nextLineId":"missing"}]}
                """, DialogueScene.class);

        int[] completed = {0};
        interaction.playDialogue(invalid, () -> completed[0]++);
        assertFalse(world.getDialogueManager().isActive());
        assertEquals(0, completed[0]);

        interaction.playDialogue(null, () -> completed[0]++);
        assertEquals(1, completed[0]);
    }

    @Test
    void startDialogue_withEmptyScene() {
        DialogueScene scene = new DialogueScene("empty", List.of());

        DialogueManager manager = new DialogueManager();
        manager.startDialogue(scene);

        assertFalse(manager.isActive());
        assertNull(manager.getCurrentLine());
    }
}
