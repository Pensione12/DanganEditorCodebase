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
        assertEquals("src/main/resources/Story/PROLOGUE/Day2/", manager.getRoot());
    }

    @Test
    void advanceAfterTrial_movesFromPrologueToChapter1Day1() {
        StoryManager manager = new StoryManager();

        manager.setStoryState(Chapter.PROLOGUE, 3);
        manager.advanceAfterTrial();

        assertEquals(Chapter.CHAPTER1, manager.getChapter());
        assertEquals(1, manager.getDay());
        assertEquals("src/main/resources/Story/CHAPTER1/Day1/", manager.getRoot());
    }

    @Test
    void advanceAfterTrial_fromChapter6GoesToEnding() {
        StoryManager manager = new StoryManager();

        manager.setStoryState(Chapter.CHAPTER6, 5);
        manager.advanceAfterTrial();

        assertEquals(Chapter.CHAPTER6, manager.getChapter());
        assertTrue(manager.isEnding());
        assertEquals("Ending", manager.getDayFolder());
        assertEquals("src/main/resources/Story/CHAPTER6/Ending/", manager.getRoot());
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