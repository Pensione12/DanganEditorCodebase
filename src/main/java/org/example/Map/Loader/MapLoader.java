package org.example.Map.Loader;

import org.example.Dialogue.DialogueLoader;
import org.example.Dialogue.DialogueScene;
import org.example.Map.Characters.NPC;
import org.example.Map.GameMap;
import org.example.Map.Loader.Data.TiledMapData;
import org.example.Map.Loader.Data.TiledObjectData;
import org.example.Map.Objects.*;
import org.example.States.SpriteStates;
import org.example.World.GameWorld;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
            LOG.info("INFO: Imported object typeof: {}", objData.type.toUpperCase());
            switch (objData.type.toUpperCase()) {
                case "DOOR":
                    String targetMapID = "NULL";
                    int targetX = -1;
                    int targetY = -1;

                    boolean isLocked = false;
                    String requiredKeyName = "NULL";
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
                        if (objData.properties.containsKey("keyname")) {
                            requiredKeyName = objData.properties.get("keyname").toString();
                        }

                        if (objData.properties.containsKey("DIALOGUE")) {
                            String dname = objData.properties.get("DIALOGUE").toString();

                            if (!dname.equalsIgnoreCase("NULL") && !dname.isBlank()) {
                                String dpath = "src/main/resources/Story/"
                                        + world.getCurrent_chapter().name()
                                        + "/Day" + world.getCurrent_day()
                                        + "/dialogues/"
                                        + dname;
                                LOG.info("INFO: path for dialouge {}", dpath);
                                ds = DialogueLoader.load(dpath);
                            }
                        }
                    }

                    obj = new Door(objData.width, objData.height, objData.x, objData.y, targetMapID, targetX, targetY,
                            isLocked, requiredKeyName, ds);
                    break;

                case "WALL":
                    obj = new Wall(objData.width, objData.height, objData.x, objData.y);
                    break;

                case "NPC":
                    NPC npc = loadNPC(objData, world);
                    map.addCharacter(npc);
                    world.addCharacter(npc);
                    break;
                case "DIALOGUE":
                    String filename = objData.properties.get("DIALOGUE").toString();
                    String dialogue_path = "src/main/resources/Story/"
                            + world.getCurrent_chapter().name() + "/Day" + world.getCurrent_day() + "/dialogues/" + filename;
                    DialogueScene dialogue_s = DialogueLoader.load(dialogue_path);
                    obj = new DialogueTrigger(objData.width, objData.height, objData.x, objData.y, dialogue_s);
                    break;

                case "BED":
                    int bedtargetX = (int) objData.properties.get("targetX");
                    int bedtargetY = (int) objData.properties.get("targetY");
                    String dialogue = objData.properties.get("DIALOGUE").toString();

                    String dialogue_p = "src/main/resources/Story/"
                            + world.getCurrent_chapter().name() + "/Day" + world.getCurrent_day() + "/dialogues/" + dialogue;
                    DialogueScene scene = DialogueLoader.load(dialogue_p);

                    obj = new Bed(objData.width, objData.height, objData.x, objData.y, bedtargetX, bedtargetY, scene);
                    break;

                case "ITEM":
                    String itemName = objData.properties.get("name").toString();
                    String itemType = objData.properties.get("itemtype").toString().toUpperCase();
                    String image = objData.properties.get("image").toString();

                    ItemType type;

                    try {
                        type = ItemType.valueOf(itemType);
                    } catch (Exception e) {
                        type = ItemType.NORMAL;
                    }

                    obj = new Item(objData.width, objData.height, objData.x, objData.y,
                            itemName, type, image, java.util.Objects.toString(objData.properties.get("description"), ""));

                    break;
            }

            if(obj != null) {
                map.addObject(obj);
            }
        }

        return map;
    }

    private static NPC loadNPC(TiledObjectData objData, GameWorld world) {
        String characterName = objData.name;
        String dialogueId = objData.properties.get("dialogue").toString();

        Map<SpriteStates, String> sprites = loadSprites(characterName);
        String dialoguePath = dialogueId.startsWith("/Story/") ? dialogueId
                : "/Story/" + world.getCurrent_chapter().name() + "/Day" + world.getCurrent_day() + "/dialogues/" + dialogueId;
        DialogueScene dialogueScene = DialogueLoader.load(dialoguePath + ".json");
        DialogueScene missingItemScene = null;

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

        if (objData.properties.containsKey("missingDialogue")) {
            String missingDialogueName = objData.properties.get("missingDialogue").toString();

            if (!missingDialogueName.equalsIgnoreCase("NULL") && !missingDialogueName.isBlank()) {
                String path = "src/main/resources/Story/"
                        + world.getCurrent_chapter().name()
                        + "/Day" + world.getCurrent_day()
                        + "/dialogues/"
                        + missingDialogueName;

                missingItemScene = DialogueLoader.load(path);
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
        sprites.put(SpriteStates.HAPPY, basePath + "HAPPY.png");
        sprites.put(SpriteStates.SPECIAL, basePath + "SPECIAL.png");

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

