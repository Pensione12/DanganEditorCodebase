package org.example.World;

import org.example.States.Chapter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.example.States.Chapter.*;

/**
 * Stores and advances the players current story position.
 * The story state is represented by the current chapter and current day.
 * This manager is used by world loading code to build paths such as
 * {@code src/main/Story/PROLOGUE/Day1/} and by trial/bed logic to advance to the
 * next day or next chapter.
 */
public class StoryManager {
    private static final Logger LOG = LoggerFactory.getLogger(StoryManager.class);

    private Chapter chapter = Chapter.PROLOGUE;
    private int day = 1;
    public Chapter getChapter() {
        return chapter;
    }

    public int getDay() {
        return day;
    }

    /**
     * Changes the current story position.
     * Invalid values are rejected and logged without changing the current state.
     * This method is useful when loading a save file or starting the game from a
     * specific chapter/day.
     *
     * @param chapter chapter to switch to
     * @param day day number inside the chapter, starting from 1
     */
    public void setStoryState(Chapter chapter, int day) {
        if (chapter == null) {
            LOG.error("ERROR: Unknown chapter");
            return;
        }

        if (day < 1) {
            LOG.error("ERROR: illegal day");
            return;
        }

        this.chapter = chapter;
        this.day = day;
    }


    public void nextDay() {
        day++;
    }

    private Chapter nextChapter(Chapter chapter) {
        return switch (chapter) {
            case PROLOGUE -> CHAPTER1;
            case CHAPTER1 -> CHAPTER2;
            case CHAPTER2 -> CHAPTER3;
            case CHAPTER3 -> CHAPTER4;
            case CHAPTER4 -> CHAPTER5;
            case CHAPTER5 -> CHAPTER6;
            case CHAPTER6 -> null;
        };
    }

    /**
     * Advances the story after a class trial is completed.
     * The current chapter is moved to the next chapter and the day is reset to 1.
     * If there is no next chapter,
     * the manager marks the story as ending
     */
    public void advanceAfterTrial() {
        Chapter nextChapter = nextChapter(chapter);

        if (nextChapter == null) {
            day = 0;
            return;
        }

        chapter = nextChapter;
        day = 1;
    }

    public boolean isEnding() {
        return day == 0;
    }

    public String getChapterFolder() {
        return chapter.name();
    }

    public String getDayFolder() {
        if (isEnding()) {
            return "Ending";
        }

        return "Day" + day;
    }

    public String getRoot() {
        return "src/main/resources/Story/"
                + getChapterFolder() + "/" + getDayFolder() + "/";
    }

    public String getTrialPath() {
        return "src/main/resources/Story/" + getChapterFolder() + "/Trial/trial1.json";
    }
}