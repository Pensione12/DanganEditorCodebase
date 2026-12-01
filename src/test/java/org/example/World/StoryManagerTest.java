package org.example.World;

import static org.junit.jupiter.api.Assertions.*;
import org.example.States.Chapter;
import org.junit.jupiter.api.Test;

class StoryManagerTest {

    @Test
    void nextDay_increasesDayButKeepsChapter() {
        StoryManager manager = new StoryManager();

        manager.setStoryState(Chapter.PROLOGUE, 1);
        manager.nextDay();

        assertEquals(Chapter.PROLOGUE, manager.getChapter());
        assertEquals(2, manager.getDay());
        assertEquals("/Story/PROLOGUE/Day2/", manager.getRoot());
    }

    @Test
    void advanceAfterTrial_movesFromPrologueToChapter1Day1() {
        StoryManager manager = new StoryManager();

        manager.setStoryState(Chapter.PROLOGUE, 3);
        manager.advanceAfterTrial();

        assertEquals(Chapter.CHAPTER1, manager.getChapter());
        assertEquals(1, manager.getDay());
        assertEquals("/Story/Chapter1/Day1/", manager.getRoot());
    }

    @Test
    void resolvesConfiguredStoryContent() {
        var manager = new StoryManager();
        var day = manager.getDayContent();

        assertEquals("MyDorm1", day.startMap());
        assertEquals(12.0, day.spawn().x());
        assertEquals("/Story/PROLOGUE/Trial/trial1.json", manager.getTrialPath());
        assertEquals("/Story/PROLOGUE/Day1/dialogues/piano.json", manager.getDialoguePath("piano.json"));

        manager.nextDay();
        assertEquals("MyDorm2", manager.getDayContent().startMap());
        assertEquals("/Story/PROLOGUE/Day1/dialogues/piano.json",
                manager.getDialoguePath("/Story/PROLOGUE/Day1/dialogues/piano"));
        assertEquals("/Story/PROLOGUE/Day2/dialogues/map2.json", manager.getDialoguePath("map2"));
    }

    @Test
    void advanceAfterTrial_fromChapter6GoesToEnding() {
        StoryManager manager = new StoryManager();

        manager.setStoryState(Chapter.CHAPTER6, 5);
        manager.advanceAfterTrial();

        assertEquals(Chapter.CHAPTER6, manager.getChapter());
        assertTrue(manager.isEnding());
        assertEquals("Ending", manager.getDayFolder());
        assertEquals("/Story/CHAPTER6/Ending/", manager.getRoot());
    }

    @Test
    void invalidStoryState_doesNotChangeCurrentState() {
        StoryManager manager = new StoryManager();

        manager.setStoryState(Chapter.CHAPTER2, 4);

        manager.setStoryState(null, 1);
        assertEquals(Chapter.CHAPTER2, manager.getChapter());
        assertEquals(4, manager.getDay());

        manager.setStoryState(Chapter.CHAPTER3, -1);
        assertEquals(Chapter.CHAPTER2, manager.getChapter());
        assertEquals(4, manager.getDay());
    }
}
