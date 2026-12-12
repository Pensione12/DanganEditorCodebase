package org.example.World;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.example.Map.Characters.NPC;
import org.example.States.ReactionState;
import org.example.utils.ResourceLoader;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/** Immutable snapshot for the handbook. Profiles supplement the NPCs defined by maps. */
public record ReportCard(String name, String role, String pose, String intro, int level, boolean available,
                         List<String> memories, boolean moreMemories, List<String> preferences) {
    private record Profile(String role, String pose, String intro, List<String> memories) {
        Profile {
            role = role == null ? "Student" : role;
            pose = pose == null ? "neutral" : pose;
            intro = intro == null ? "" : intro;
            memories = memories == null ? List.of() : List.copyOf(memories);
        }
    }

    private static final Map<String, Profile> PROFILES = load();

    private static Map<String, Profile> load() {
        try (var reader = ResourceLoader.openReader("/GameAssets/report-cards.json")) {
            if (reader != null) return Map.copyOf(new Gson().fromJson(reader, new TypeToken<Map<String, Profile>>() {}));
        } catch (IOException | RuntimeException e) {
            LoggerFactory.getLogger(ReportCard.class).warn("Cannot read report cards", e);
        }
        return Map.of();
    }

    public static List<ReportCard> roster(GameWorld world) {
        var names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        var free = world.getFreeTimeManager();
        var gifts = free.giftHistory();
        var meetings = free.completedMeetings();
        for (var c : world.getCharacters()) {
            if (c instanceof NPC && c.getName() != null && !c.getName().isBlank()) names.add(c.getName().strip());
        }
        for (var name : PROFILES.keySet()) {
            if (free.friendshipLevel(name) > 0 || !free.giftsFor(name).isEmpty()) names.add(name);
        }
        names.addAll(meetings.keySet());
        names.addAll(gifts.keySet());
        return names.stream().map(name -> forCharacter(world, name)).toList();
    }

    public static ReportCard forCharacter(GameWorld world, String name) {
        var profile = PROFILES.getOrDefault(name, new Profile(null, null, null, null));
        var free = world.getFreeTimeManager();
        int level = free.friendshipLevel(name);
        var known = free.giftsFor(name);
        var preferences = world.getPreferences();
        var lines = new ArrayList<String>();
        for (var reaction : ReactionState.values()) {
            var ids = new TreeSet<String>();
            if (level > 0) ids.addAll(preferences.itemsFor(name, reaction));
            for (var id : known) if (preferences.reactionFor(name, id) == reaction) ids.add(id);
            if (ids.isEmpty()) continue;
            String label = switch (reaction) {
                case LOVES -> "Loves";
                case LIKES -> "Likes";
                case NEUTRAL -> "Neutral";
                case BAD -> "Dislikes";
                case HATES -> "Hates";
            };
            var gifts = ids.stream().map(id -> {
                var item = world.findItem(id);
                return (item == null ? id : item.name()) + (known.contains(id) ? " (given)" : "");
            }).toList();
            lines.add(label + "  /  " + String.join(", ", gifts));
        }
        var memories = profile.memories();
        boolean here = world.getCharacters().stream().anyMatch(c -> c instanceof NPC && name.equalsIgnoreCase(c.getName()));
        return new ReportCard(name, profile.role(), profile.pose(), profile.intro(), level, here && free.isAvailable(name),
                List.copyOf(memories.subList(0, Math.min(level, memories.size()))), level < memories.size(), List.copyOf(lines));
    }
}
