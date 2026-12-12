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
import java.util.Set;
import java.util.LinkedHashSet;

public final class FreeTimeManager {
    private static final Logger LOG = LoggerFactory.getLogger(FreeTimeManager.class);

    private final GameWorld world;
    private final Map<String, Integer> completed = new HashMap<>();
    private final Map<String, Set<String>> gifts = new HashMap<>();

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
        String key = characterKey(character);
        int meeting = completedMeetings(character) + 1;
        return dialogue.startDialogue(scene, () -> completed.put(key, meeting));
    }

    public int completedMeetings(String character) {
        return completed.getOrDefault(characterKey(character), 0);
    }

    public int friendshipLevel(String character) {
        return completedMeetings(character);
    }

    void rememberGift(String character, String id) {
        gifts.computeIfAbsent(characterKey(character), key -> new LinkedHashSet<>()).add(id);
    }

    public Set<String> giftsFor(String character) {
        return Set.copyOf(gifts.getOrDefault(characterKey(character), Set.of()));
    }

    public Map<String, List<String>> giftHistory() {
        var result = new HashMap<String, List<String>>();
        gifts.forEach((name, ids) -> result.put(name, List.copyOf(ids)));
        return Map.copyOf(result);
    }

    public void restoreGiftHistory(Map<String, List<String>> history) {
        gifts.clear();
        history.forEach((name, ids) -> ids.forEach(id -> rememberGift(name, id)));
    }

    public Map<String, Integer> completedMeetings() {
        return Map.copyOf(completed);
    }

    public void restoreCompletedMeetings(Map<String, Integer> counts) {
        completed.clear();
        counts.forEach((character, count) -> completed.merge(characterKey(character), count, Math::max));
    }

    private static String characterKey(String character) {
        return character == null ? "" : character.strip().toLowerCase(Locale.ROOT);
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
