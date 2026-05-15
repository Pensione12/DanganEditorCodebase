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

import java.util.HashMap;
import java.util.Map;

/**
 * Converts loaded data from {@link TiledLoader}
 * Transforms Tiled objects into game-specific objects such as {@link Wall} and {@link Door}
 * Creates {@link GameMap}.
 */
public class MapLoader {


    /**
     * Loads a map from path and converts it into a {@link GameMap}.
     *
     * @param path path to the TMJ map file
     * @return fully initialized {@link GameMap} with layers and objects
     */
    public static GameMap loadMap(String path, GameWorld world) {

        TiledMapData tiledData = TiledLoader.load(path);

        GameMap map = new GameMap(getMapID(path), tiledData.width, tiledData.height);
        map.setLayers(tiledData.layers);

        for(TiledObjectData objData : tiledData.objects) {
            GameMapObject obj = null;
            System.out.println("Got obj type " + objData.type.toUpperCase());
            switch (objData.type.toUpperCase()) {
                case "DOOR":
                    String targetMapID = objData.properties.get("targetMapID").toString();
                    int targetX = ((Number) objData.properties.get("targetX")).intValue();
                    int targetY = ((Number) objData.properties.get("targetY")).intValue();

                    if(targetMapID.equalsIgnoreCase("NULL")) {
                        targetMapID = "";
                        targetX = -1;
                        targetY = -1;
                    }

                    boolean isLocked = (boolean) objData.properties.get("islocked");
                    String requiredKeyName = "NULL";
                    String dname = "";
                    DialogueScene ds = null;

                    if(isLocked) {
                        requiredKeyName = objData.properties.get("keyname").toString();
                        dname = objData.properties.get("DIALOGUE").toString();
                        String dpath = "Game/src/main/resources/Story/"
                                + world.getCurrent_chapter().name() + "/Day" + world.getCurrent_day() + "/dialogues/" + dname;
                        ds = DialogueLoader.load(dpath);
                    }

                    obj = new Door(objData.width, objData.height, objData.x, objData.y, targetMapID, targetX, targetY, isLocked, requiredKeyName, ds);
                    break;

                case "WALL":
                    obj = new Wall(objData.width, objData.height, objData.x, objData.y);
                    break;

                case "NPC":
                    map.addCharacter(loadNPC(objData, world));
                    world.addCharacter(loadNPC(objData, world));
                    break;
                case "DIALOGUE":
                    String filename = objData.properties.get("DIALOGUE").toString();
                    String dialogue_path = "Game/src/main/resources/Story/"
                            + world.getCurrent_chapter().name() + "/Day" + world.getCurrent_day() + "/dialogues/" + filename;
                    DialogueScene dialogue_s = DialogueLoader.load(dialogue_path);
                    obj = new DialogueTrigger(objData.width, objData.height, objData.x, objData.y, dialogue_s);
                    break;

                case "BED":
                    int bedtargetX = (int) objData.properties.get("targetX");
                    int bedtargetY = (int) objData.properties.get("targetY");
                    String dialogue = objData.properties.get("DIALOGUE").toString();

                    String dialogue_p = "Game/src/main/resources/Story/"
                            + world.getCurrent_chapter().name() + "/Day" + world.getCurrent_day() + "/dialogues/" + dialogue;
                    DialogueScene scene = DialogueLoader.load(dialogue_p);

                    obj = new Bed(objData.width, objData.height, objData.x, objData.y, bedtargetX, bedtargetY, scene);
                    break;

                case "ITEM":
                    String itemName = objData.properties.get("name").toString();
                    String itemType = objData.properties.get("itemtype").toString().toUpperCase();

                    ItemType type;

                    try {
                        type = ItemType.valueOf(itemType);
                    } catch (Exception e) {
                        type = ItemType.NORMAL;
                    }

                    obj = new Item(
                            objData.width,
                            objData.height,
                            objData.x,
                            objData.y,
                            itemName,
                            type);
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
        DialogueScene dialogueScene = DialogueLoader.load("Game/src/main/resources/Story/"
                + world.getCurrent_chapter().name() + "/Day" + world.getCurrent_day() + "/dialogues/" + dialogueId + ".json");

        System.out.println(dialogueId);

        return new NPC(16, 16, objData.x / 16, objData.y / 16, sprites, dialogueScene, characterName);
    }

    public static Map<SpriteStates, String> loadSprites(String characterName) {
        Map<SpriteStates, String> sprites = new HashMap<>();

        String basePath =
                "C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\sprites\\characters\\"
                        + characterName + "\\";

        sprites.put(SpriteStates.STILL, basePath + "STILL.png");
        sprites.put(SpriteStates.WALK1, basePath + "WALK1.png");
        sprites.put(SpriteStates.WALK2, basePath + "WALK2.png");
        sprites.put(SpriteStates.HAPPY, basePath + "HAPPY.png");
        sprites.put(SpriteStates.SPECIAL, basePath + "SPECIAL.png");

        System.out.println(sprites);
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

