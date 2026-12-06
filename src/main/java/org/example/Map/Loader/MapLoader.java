package org.example.Map.Loader;

import org.example.Dialogue.DialogueLoader;
import org.example.Dialogue.DialogueScene;
import org.example.Inventory.InventoryItem;
import org.example.Inventory.ItemType;
import org.example.Map.Characters.NPC;
import org.example.Map.GameMap;
import org.example.Map.Interactable;
import org.example.Map.Loader.Data.TiledMapData;
import org.example.Map.Loader.Data.TiledObjectData;
import org.example.Map.Objects.*;
import org.example.States.SpriteStates;
import org.example.World.DaytimeEvents.Event;
import org.example.World.GameWorld;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Converts loaded data from {@link TiledLoader}
 * Transforms Tiled objects into game-specific objects such as {@link Wall} and {@link Door}
 * Creates {@link GameMap}.
 */
public class MapLoader {

    private static final Logger LOG = LoggerFactory.getLogger(MapLoader.class);
    /**
     * Loads a map from path and converts it into a {@link GameMap}.
     *
     * @param path path to the TMJ map file
     * @return fully initialized {@link GameMap} with layers and objects
     */
    public static GameMap loadMap(String path, GameWorld world) {

        return loadMap(path, world, TiledLoader.load(path));
    }

    public static GameMap loadMap(String path, GameWorld world, TiledMapData tiledData) {

        GameMap map = new GameMap(getMapID(path), tiledData.width, tiledData.height);
        map.setLayers(tiledData.layers);

        for(TiledObjectData objData : tiledData.objects) {
            GameMapObject obj = null;
            String type = Objects.toString(objData.type, "").toUpperCase(Locale.ROOT);
            LOG.info("INFO: Imported object typeof: {}", type);
            switch (type) {
                case "DOOR":
                    String targetMapID = "NULL";
                    int targetX = -1;
                    int targetY = -1;

                    boolean isLocked = false;
                    String requiredKeyName = "NULL";
                    String requiredKeyId = null;
                    DialogueScene ds = null;

                    if (objData.properties.containsKey("targetMapID")) {
                        targetMapID = objData.properties.get("targetMapID").toString();
                    }

                    if (objData.properties.containsKey("targetX")) {
                        targetX = Integer.parseInt(objData.properties.get("targetX").toString());
                    }

                    if (objData.properties.containsKey("targetY")) {
                        targetY = Integer.parseInt(objData.properties.get("targetY").toString());
                    }

                    if (objData.properties.containsKey("islocked")) {
                        isLocked = Boolean.parseBoolean(objData.properties.get("islocked").toString());
                    }

                    if (isLocked) {
                        requiredKeyId = Objects.toString(objData.properties.get("keyId"), "").trim();
                        if (requiredKeyId.isEmpty()) requiredKeyId = null;
                        if (objData.properties.containsKey("keyname")) {
                            requiredKeyName = objData.properties.get("keyname").toString();
                        }

                        ds = loadDialogue(world, objData.properties.get("DIALOGUE"));
                    }

                    obj = new Door(objData.id, objData.width, objData.height, objData.x, objData.y,
                            targetMapID, targetX, targetY, isLocked, requiredKeyName, requiredKeyId, ds);
                    break;

                case "WALL":
                    obj = new Wall(objData.width, objData.height, objData.x, objData.y);
                    break;

                case "NPC":
                    NPC npc = loadNPC(objData, world);
                    map.addCharacter(npc);
                    world.addCharacter(npc);
                    addStoryEvent(map, npc, objData);
                    break;
                case "DIALOGUE":
                    DialogueScene triggerScene = loadDialogue(world, objData.properties.get("DIALOGUE"));
                    obj = new DialogueTrigger(objData.width, objData.height, objData.x, objData.y, triggerScene);
                    break;

                case "CUTSCENE":
                    String video = Objects.toString(objData.properties.get("video"), "");
                    if (!video.isBlank()) {
                        obj = new CutsceneTrigger(objData.width, objData.height, objData.x, objData.y, video);
                    }
                    break;

                case "INVESTIGATION":
                    String investigationVideo = Objects.toString(objData.properties.get("video"), "");
                    DialogueScene investigationIntro = loadDialogue(world, objData.properties.get("dialogue"));
                    obj = investigationVideo.isBlank()
                            ? new InvestigationTrigger(objData.width, objData.height, objData.x, objData.y, investigationIntro)
                            : new InvestigationCutsceneTrigger(objData.width, objData.height, objData.x, objData.y,
                                    investigationVideo, investigationIntro);
                    break;

                case "BED":
                    int bedtargetX = (int) objData.properties.get("targetX");
                    int bedtargetY = (int) objData.properties.get("targetY");
                    DialogueScene scene = loadDialogue(world, objData.properties.get("DIALOGUE"));

                    obj = new Bed(objData.width, objData.height, objData.x, objData.y, bedtargetX, bedtargetY, scene);
                    break;

                case "ITEM":
                    var item = loadItem(objData, world);
                    if (item != null) {
                        obj = new ItemPickup(objData.id, objData.width, objData.height, objData.x, objData.y, item);
                    }
                    break;
            }

            if (obj != null && map.addObject(obj) && obj instanceof Interactable interaction) {
                addStoryEvent(map, interaction, objData);
            }
        }

        return map;
    }

    private static void addStoryEvent(GameMap map, Interactable interaction, TiledObjectData data) {
        String id = Objects.toString(data.properties.get("eventId"), "").strip();
        String nextId = Objects.toString(data.properties.get("nextEventId"), "").strip();
        if (!id.isEmpty()) map.addStoryEvent(interaction, new Event(id, nextId));
        else if (!nextId.isEmpty()) LOG.warn("Missing eventId on {} object {}", map.getId(), data.id);
    }

    private static InventoryItem loadItem(TiledObjectData data, GameWorld world) {
        var properties = data.properties;
        String id = Objects.toString(properties.get("itemId"), "").trim();
        if (!id.isEmpty()) {
            var item = world.findItem(id);
            if (item == null) LOG.warn("Unknown item ID {} on Tiled object {}", id, data.id);
            return item;
        }

        String name = Objects.toString(properties.get("name"), "");
        if (name.isBlank()) {
            LOG.warn("Missing item name on Tiled object {}", data.id);
            return null;
        }

        ItemType type;
        try {
            type = ItemType.valueOf(Objects.toString(properties.get("itemtype"), "").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            type = ItemType.NORMAL;
        }
        return new InventoryItem(name, name, type, Objects.toString(properties.get("image"), ""),
                Objects.toString(properties.get("description"), ""));
    }

    private static DialogueScene loadDialogue(GameWorld world, Object name) {
        String path = world.getStoryManager().getDialoguePath(Objects.toString(name, null));
        return path == null ? null : DialogueLoader.load(path);
    }

    private static NPC loadNPC(TiledObjectData objData, GameWorld world) {
        String characterName = objData.name;
        Map<SpriteStates, String> sprites = loadSprites(characterName);
        DialogueScene dialogueScene = loadDialogue(world, objData.properties.get("dialogue"));
        DialogueScene missingItemScene = loadDialogue(world, objData.properties.get("missingDialogue"));

        List<String> requiredItems = new ArrayList<>();

        if (objData.properties.containsKey("requiredItems")) {
            String requiredItemsText = objData.properties.get("requiredItems").toString();

            if (!requiredItemsText.equalsIgnoreCase("NULL") && !requiredItemsText.isBlank()) {
                String[] parts = requiredItemsText.split(",");

                for (String part : parts) {
                    String itemName = part.trim();

                    if (!itemName.isBlank()) {
                        requiredItems.add(itemName);
                    }
                }
            }
        }


        return new NPC(16, 16, objData.x / 16, objData.y / 16, sprites, dialogueScene, characterName,
                requiredItems, missingItemScene);
    }
    public static Map<SpriteStates, String> loadSprites(String characterName) {
        Map<SpriteStates, String> sprites = new HashMap<>();

        String basePath =
                "/sprites/characters/"
                        + characterName + "/";

        sprites.put(SpriteStates.STILL, basePath + "STILL.png");
        for (SpriteStates pose : List.of(SpriteStates.WALK1, SpriteStates.WALK2)) {
            String path = basePath + pose.name() + ".png";
            if (MapLoader.class.getResource(path) != null) sprites.put(pose, path);
        }

        LOG.info("INFO: Loaded sprites: {}", sprites);
        return sprites;
    }

    /**
     * Gets MapId for eazier refering
     *
     * @param path path to map
     * @return MapId typeof String
     */
    private static String getMapID(String path) {
        String filename = new java.io.File(path).getName();
        return filename.replace(".tmj", "");
    }
}
