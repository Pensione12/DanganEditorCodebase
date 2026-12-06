package org.example.Inventory;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.example.States.ReactionState;
import org.example.utils.ResourceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class Preferences {
    private static final Logger LOG = LoggerFactory.getLogger(Preferences.class);
    private static final String PATH = "/GameAssets/Items/preferences.json";
    private static final TypeToken<Map<String, Map<String, List<String>>>> JSON = new TypeToken<>() {};

    private final Map<String, Map<ReactionState, List<String>>> byCharacter;

    private Preferences(Map<String, Map<ReactionState, List<String>>> byCharacter) {
        this.byCharacter = Map.copyOf(byCharacter);
    }

    public static Preferences load() {
        return load(PATH);
    }

    public static Preferences load(String path) {
        try (var reader = ResourceLoader.openReader(path)) {
            if (reader == null) return new Preferences(Map.of());
            var data = new Gson().fromJson(reader, JSON);
            if (data == null) return new Preferences(Map.of());

            Map<String, Map<ReactionState, List<String>>> characters = new HashMap<>();
            for (var character : data.entrySet()) {
                String name = normalize(character.getKey());
                if (name.isEmpty() || characters.putIfAbsent(name, parseReactions(character.getValue())) != null) {
                    throw new IllegalArgumentException("Invalid or duplicate character: " + character.getKey());
                }
            }
            return new Preferences(characters);
        } catch (IOException | RuntimeException exception) {
            LOG.warn("Cannot load gift preferences {}", path, exception);
            return new Preferences(Map.of());
        }
    }

    public ReactionState reactionFor(String character, String itemId) {
        if (itemId == null) return ReactionState.NEUTRAL;
        var reactions = byCharacter.getOrDefault(normalize(character), Map.of());
        for (var reaction : reactions.entrySet()) {
            if (reaction.getValue().contains(itemId)) return reaction.getKey();
        }
        return ReactionState.NEUTRAL;
    }

    public List<String> itemsFor(String character, ReactionState reaction) {
        if (reaction == null) return List.of();
        return byCharacter.getOrDefault(normalize(character), Map.of()).getOrDefault(reaction, List.of());
    }

    private static Map<ReactionState, List<String>> parseReactions(Map<String, List<String>> source) {
        var reactions = new EnumMap<ReactionState, List<String>>(ReactionState.class);
        Set<String> assigned = new HashSet<>();
        for (var entry : source.entrySet()) {
            var reaction = ReactionState.valueOf(entry.getKey().strip().toUpperCase(Locale.ROOT));
            var items = List.copyOf(entry.getValue());
            if (reactions.putIfAbsent(reaction, items) != null) {
                throw new IllegalArgumentException("Duplicate reaction: " + reaction);
            }
            for (String id : items) {
                if (id.isBlank() || !assigned.add(id)) {
                    throw new IllegalArgumentException("Blank or duplicate gift ID: " + id);
                }
            }
        }
        return Map.copyOf(reactions);
    }

    private static String normalize(String character) {
        return character == null ? "" : character.strip().toLowerCase(Locale.ROOT);
    }
}
