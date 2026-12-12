package org.example.Save;

import org.example.Dialogue.Backlog;
import org.example.Dialogue.DialogueManager;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.World.GameWorld;
import org.example.World.ReportCard;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class HandbookTest {
    private static final String STUDENT = "Kaede Akamatsu";
    private final GameWorld world = new GameWorld(new Player(16, 16, 0, 0, Map.of(), "Player"));
    private final DialogueManager dialogue = world.getDialogueManager();

    @Test
    void cancellingMeetingAndGiftDoesNotUnlockAnythingOrRecordUnchosenLines() {
        var free = world.getFreeTimeManager();
        assertTrue(free.tryStartMeeting(STUDENT));
        assertTrue(dialogue.visibleHistory().isEmpty());
        dialogue.nextLine();
        dialogue.nextLine();
        assertEquals(1, dialogue.visibleHistory().size());
        assertTrue(dialogue.choose(1));
        assertEquals("You", dialogue.backlog().entries().getLast().speaker());
        dialogue.nextLine();
        dialogue.nextLine();
        dialogue.nextLine();
        assertTrue(dialogue.choose(0));
        assertNotNull(dialogue.pendingGift());
        dialogue.cancelGift();
        assertEquals(5, dialogue.visibleHistory().size());
        assertTrue(dialogue.visibleHistory().stream().noneMatch(e -> e.text().contains("end window")));
        dialogue.endDialogue();
        var card = ReportCard.forCharacter(world, STUDENT);
        assertEquals(0, card.level());
        assertTrue(card.preferences().isEmpty());
        assertTrue(card.memories().isEmpty());
        assertTrue(card.moreMemories());
        assertTrue(free.isAvailable(STUDENT));
    }

    @Test
    void onlyDeliveredGiftsAndCompletedFreeTimeRevealDetails() {
        world.setCurrentMap(new GameMap("dorm", 20, 20));
        assertTrue(world.getFreeTimeManager().tryStartMeeting(STUDENT));
        dialogue.nextLine();
        assertTrue(dialogue.choose(0));
        dialogue.nextLine();
        dialogue.nextLine();
        dialogue.nextLine();
        assertTrue(dialogue.choose(0));
        var gift = world.findItem("rehearsal_mask");
        assertFalse(world.giveDialogueGift(gift));
        assertTrue(world.giveItem(gift.id()));
        assertTrue(world.giveDialogueGift(gift));
        assertFalse(world.giveDialogueGift(gift));
        assertEquals("You", dialogue.backlog().entries().getLast().speaker());
        var early = ReportCard.forCharacter(world, STUDENT);
        assertEquals(0, early.level());
        assertEquals(1, early.preferences().size());
        assertTrue(early.preferences().getFirst().contains("(given)"));
        dialogue.nextLine();
        dialogue.nextLine();
        assertFalse(dialogue.isActive());
        var card = ReportCard.roster(world).getFirst();
        assertEquals(STUDENT, card.name());
        assertEquals(1, card.level());
        assertEquals(1, card.memories().size());
        assertFalse(card.moreMemories());
        assertTrue(card.preferences().size() > 1);
        var save = SaveManager.capture(world);
        assertEquals(dialogue.backlog().entries(), SaveManager.readHistory(save));
        assertEquals(world.getFreeTimeManager().giftHistory(), SaveManager.readGifts(save));
    }

    @Test
    void oldSavesAndUnknownContactsHaveSafeDefaults() {
        var save = new Properties();
        assertTrue(SaveManager.readGifts(save).isEmpty());
        assertTrue(SaveManager.readHistory(save).isEmpty());
        assertEquals("Student", ReportCard.forCharacter(world, "New NPC").role());
        assertFalse(dialogue.playVoice("missing-voice.wav"));
    }

    @Test
    void onlyTheLastTwoHundredEntriesSurviveRestore() {
        var history = IntStream.range(0, 204).mapToObj(i ->
                new Backlog.Entry("Speaker", "Text " + i, "voice.wav")).toList();
        dialogue.backlog().restore(history);
        assertEquals(history.subList(4, 204), dialogue.backlog().entries());
        dialogue.backlog().restore(List.of());
        assertTrue(dialogue.backlog().entries().isEmpty());
    }
}
