package org.example.World;

import org.example.States.Chapter;
import org.example.States.GameStates;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

import static org.example.States.Chapter.*;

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