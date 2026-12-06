package org.example.World;

import org.example.Dialogue.DialogueLoader;
import org.example.Map.Characters.GameMapCharacter;
import org.example.Map.Characters.NPC;
import org.example.utils.ResourceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class FreeTimeManager {
    private static final Logger LOG = LoggerFactory.getLogger(FreeTimeManager.class);

    private final GameWorld world;
    private final Map<String, Integer> completed = new HashMap<>();

    FreeTimeManager(GameWorld world) {
        this.world = world;
    }

    public List<String> availableCharacters() {
        return world.getCharacters().stream()
                .filter(NPC.class::isInstance)
                .map(GameMapCharacter::getName)
                .distinct()
                .filter(this::isAvailable)
                .toList();
    }

    public boolean isAvailable(String character) {
        return nextDialogue(character) != null;
    }

    public boolean tryStartMeeting(String character) {
        var dialogue = world.getDialogueManager();
        if (dialogue.isActive()) return false;

        String path = nextDialogue(character);
        if (path == null) return false;

        var scene = DialogueLoader.load(path);
        String key = character.strip().toLowerCase(Locale.ROOT);
        int meeting = completedMeetings(character) + 1;
        return dialogue.startDialogue(scene, () -> completed.put(key, meeting));
    }

    public int completedMeetings(String character) {
        return completed.getOrDefault(character.strip().toLowerCase(Locale.ROOT), 0);
    }

    public Map<String, Integer> completedMeetings() {
        return Map.copyOf(completed);
    }

    public void restoreCompletedMeetings(Map<String, Integer> counts) {
        completed.clear();
        completed.putAll(counts);
    }

    private String nextDialogue(String character) {
        if (!world.isFreeTime() || character == null || character.isBlank()) return null;

        var story = world.getStoryManager();
        var schedule = story.getFreeTimeContent();
        if (schedule != null && !schedule.allows(story.getDayFolder(), character)) return null;

        String path = "/sprites/characters/" + character.strip() + "/freetimes/" + (completedMeetings(character) + 1) + ".json";
        try {
            return ResourceLoader.find(path) == null ? null : path;
        } catch (IOException exception) {
            LOG.warn("Cannot find Free Time dialogue {}", path, exception);
            return null;
        }
    }
}
