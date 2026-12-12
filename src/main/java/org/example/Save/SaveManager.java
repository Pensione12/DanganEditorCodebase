package org.example.Save;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.example.Dialogue.Backlog;
import org.example.Inventory.InventoryItem;
import org.example.Inventory.ItemType;
import org.example.Map.Objects.Door;
import org.example.Map.Objects.ItemPickup;
import org.example.States.Chapter;
import org.example.States.GameStates;
import org.example.World.GameWorld;
import org.example.World.GameWorldLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class SaveManager {
    private static final Gson JSON = new Gson();
    private static final Logger LOG = LoggerFactory.getLogger(SaveManager.class);
    private static final Path SAVE_FILE = Path.of("save.properties");
    private static final String MAP_OBJECTS_SAVED = "mapObjects.saved";
    private static final String DAYTIME_EVENT = "daytime.eventId";
    private static final String FREE_TIME_COMPLETED = "freeTime.completed.";

    public static void save(GameWorld world) {
        try {
            Properties save = capture(world);
            Path temporary = Files.createTempFile(SAVE_FILE.toAbsolutePath().getParent(), "save-", ".tmp");
            try {
                try (var out = Files.newOutputStream(temporary)) {
                    save.store(out, "Game Save");
                }
                try {
                    Files.move(temporary, SAVE_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException exception) {
                    Files.move(temporary, SAVE_FILE, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException | RuntimeException exception) {
            LOG.warn("Cannot save game", exception);
        }
    }

    public static boolean hasSave() {
        return Files.isRegularFile(SAVE_FILE) && Files.isReadable(SAVE_FILE);
    }

    public static boolean load(GameWorld world) {
        if (!hasSave()) return false;
        try {
            Properties save = new Properties();
            try (var in = Files.newInputStream(SAVE_FILE)) {
                save.load(in);
            }
            Chapter chapter = Chapter.valueOf(required(save, "chapter"));
            int day = Integer.parseInt(required(save, "day"));
            String mapId = required(save, "mapID");
            double x = Double.parseDouble(required(save, "playerX"));
            double y = Double.parseDouble(required(save, "playerY"));
            if (day < 1 || !Double.isFinite(x) || !Double.isFinite(y)) {
                throw new IllegalArgumentException("Invalid day or player position");
            }
            List<InventoryItem> items = loadInventory(save);
            var history = readHistory(save);
            var gifts = readGifts(save);
            var meetingsCompleted = new HashMap<String, Integer>();
            for (String key : save.stringPropertyNames()) {
                if (!key.startsWith(FREE_TIME_COMPLETED)) continue;
                String character = key.substring(FREE_TIME_COMPLETED.length());
                int count = Integer.parseInt(save.getProperty(key));
                if (character.isBlank() || count < 0) throw new IllegalArgumentException("Invalid Free Time progress: " + key);
                if (count > 0) meetingsCompleted.put(character, count);
            }

            GameWorld prepared = new GameWorld(world.getPlayer());
            prepared.getStoryManager().setStoryState(chapter, day);
            if (!GameWorldLoader.loadDay(prepared) || !prepared.getMaps().containsKey(mapId)) {
                throw new IllegalArgumentException("Saved map not found: " + mapId);
            }
            restoreMapObjects(prepared, save, items);

            world.getStoryManager().setStoryState(chapter, day);
            world.setCurrent_phaze(switch (save.getProperty("phase", "")) {
                case "DAILYLIFE" -> GameStates.DAILYLIFE;
                case "INVESTIGATION" -> GameStates.INVESTIGATION;
                default -> prepared.getBasePhase();
            });
            world.getMaps().clear();
            world.getMaps().putAll(prepared.getMaps());
            world.getDaytimeEvents().load(world.getMaps().values(),
                    save.getProperty(DAYTIME_EVENT, prepared.getDaytimeEvents().activeId()));
            world.getBackgrounds().clear();
            world.getBackgrounds().putAll(prepared.getBackgrounds());
            world.getCharacters().clear();
            world.getCharacters().addAll(prepared.getCharacters());
            var inventory = world.getPlayer().getInventory();
            inventory.clear();
            inventory.addAll(items);
            world.changeMap(mapId, x, y);
            world.getFreeTimeManager().restoreCompletedMeetings(meetingsCompleted);
            world.getFreeTimeManager().restoreGiftHistory(gifts);
            world.getDialogueManager().backlog().restore(history);
            return true;
        } catch (IOException | RuntimeException exception) {
            LOG.warn("Cannot load game", exception);
            return false;
        }
    }

    static List<Backlog.Entry> readHistory(Properties save) {
        try {
            return List.copyOf(JSON.fromJson(save.getProperty("dialogue.history", "[]"),
                    new TypeToken<List<Backlog.Entry>>() {}));
        } catch (RuntimeException e) {
            LOG.warn("Ignoring malformed dialogue history", e);
            return List.of();
        }
    }

    static Map<String, List<String>> readGifts(Properties save) {
        try {
            var gifts = JSON.fromJson(save.getProperty("freeTime.gifts", "{}"),
                    new TypeToken<Map<String, List<String>>>() {});
            gifts.replaceAll((key, ids) -> List.copyOf(ids));
            return Map.copyOf(gifts);
        } catch (RuntimeException e) {
            LOG.warn("Ignoring malformed gift history", e);
            return Map.of();
        }
    }

    static Properties capture(GameWorld world) {
        Properties save = new Properties();
        save.setProperty("chapter", world.getCurrent_chapter().name());
        save.setProperty("day", String.valueOf(world.getCurrent_day()));
        save.setProperty("phase", world.getBasePhase().name());
        save.setProperty(DAYTIME_EVENT, world.getDaytimeEvents().activeId());
        save.setProperty("dialogue.history", JSON.toJson(world.getDialogueManager().backlog().entries()));
        save.setProperty("freeTime.gifts", JSON.toJson(world.getFreeTimeManager().giftHistory()));
        world.getFreeTimeManager().completedMeetings().forEach((character, count) ->
                save.setProperty(FREE_TIME_COMPLETED + character, String.valueOf(count)));
        save.setProperty("mapID", world.getCurrentMap().getId());
        save.setProperty("playerX", String.valueOf(world.getPlayer().getX()));
        save.setProperty("playerY", String.valueOf(world.getPlayer().getY()));

        var items = world.getPlayer().getInventory();
        save.setProperty("inventorySize", String.valueOf(items.size()));
        for (int i = 0; i < items.size(); i++) {
            InventoryItem item = items.get(i);
            String key = "inventory." + i + ".";
            save.setProperty(key + "id", item.id());
            save.setProperty(key + "name", item.name());
            save.setProperty(key + "type", item.type().name());
            save.setProperty(key + "image", item.image());
            save.setProperty(key + "description", item.description());
        }

        save.setProperty(MAP_OBJECTS_SAVED, "true");
        for (var map : world.getMaps().values()) {
            for (var object : map.getObjects()) {
                if (object instanceof ItemPickup pickup && pickup.placementId() > 0 && pickup.isPickedUp()) {
                    save.setProperty(mapObjectKey(map.getId(), pickup.placementId()), "true");
                } else if (object instanceof Door door && door.placementId() > 0 && !door.isLocked()) {
                    save.setProperty(mapObjectKey(map.getId(), door.placementId()), "true");
                }
            }
        }
        return save;
    }

    static void restoreMapObjects(GameWorld world, Properties save, List<InventoryItem> inventory) {
        boolean legacy = !save.containsKey(MAP_OBJECTS_SAVED);
        var legacyNames = new HashSet<String>();
        if (legacy) {
            inventory.forEach(item -> legacyNames.add(item.name()));
        }

        for (var map : world.getMaps().values()) {
            for (var object : map.getObjects()) {
                if (object instanceof ItemPickup pickup) {
                    var item = pickup.item();
                    if (legacy ? legacyNames.contains(item.name()) || legacyNames.contains(item.id())
                            : isObjectMarked(save, map.getId(), pickup.placementId())) {
                        pickup.markPickedUp();
                    }
                } else if (object instanceof Door door && !legacy
                        && isObjectMarked(save, map.getId(), door.placementId())) {
                    door.setLocked(false);
                }
            }
        }
    }

    private static String mapObjectKey(String mapId, int placementId) {
        return "mapObjects." + mapId + "." + placementId;
    }

    private static boolean isObjectMarked(Properties save, String mapId, int placementId) {
        return placementId > 0 && "true".equals(save.getProperty(mapObjectKey(mapId, placementId)));
    }

    static List<InventoryItem> loadInventory(Properties save) {
        int size = Integer.parseInt(save.getProperty("inventorySize", "0"));
        if (size < 0) throw new IllegalArgumentException("Invalid inventory size");
        List<InventoryItem> items = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            String key = "inventory." + i + ".";
            String name = required(save, key + "name");
            items.add(new InventoryItem(save.getProperty(key + "id", name), name,
                    ItemType.valueOf(required(save, key + "type")), save.getProperty(key + "image", ""),
                    save.getProperty(key + "description", "")));
        }
        return items;
    }

    private static String required(Properties save, String key) {
        String value = save.getProperty(key);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Missing " + key);
        return value;
    }
}
