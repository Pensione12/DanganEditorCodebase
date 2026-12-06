package org.example.World;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import org.example.States.Chapter;
import org.example.States.GameStates;
import org.example.utils.ResourceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;
import java.util.Map;

record StoryContent(Map<Chapter, ChapterContent> chapters) {
    private static final String PATH = "/Story/story.json";
    private static final Logger LOG = LoggerFactory.getLogger(StoryContent.class);

    static StoryContent load() {
        try (var reader = ResourceLoader.openReader(PATH)) {
            if (reader != null) {
                var content = new Gson().fromJson(reader, StoryContent.class);
                if (content != null && content.chapters() != null) return content;
            }
        } catch (IOException | JsonParseException exception) {
            LOG.warn("Cannot load story config {}", PATH, exception);
        }
        return new StoryContent(Map.of());
    }

    ChapterContent chapter(Chapter chapter) {
        var content = chapters.get(chapter);
        return content != null ? content : new ChapterContent(null, null, null, null);
    }

    record ChapterContent(String folder, String trial, Map<String, DayContent> days, FreeTimeContent freeTime) {
        DayContent day(String name) {
            var content = days == null ? null : days.get(name);
            return content != null ? content : new DayContent(null, null, null, null, null, null);
        }
    }

    record DayContent(List<String> maps, String startMap, String dialogues, Spawn spawn, GameStates phase, String startEventId) {}

    record FreeTimeContent(Map<String, List<String>> availability) {
        boolean allows(String day, String character) {
            if (availability == null) return true;

            var characters = availability.get(day);
            return characters != null && characters.stream().anyMatch(character::equalsIgnoreCase);
        }
    }

    record Spawn(Double x, Double y) {
        boolean isValid() {
            return x != null && y != null && Double.isFinite(x) && Double.isFinite(y);
        }
    }
}
