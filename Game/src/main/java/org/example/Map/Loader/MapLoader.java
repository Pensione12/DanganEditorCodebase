package org.example.Map.Loader;

import org.example.Dialogue.DialogueLoader;
import org.example.Dialogue.DialogueScene;
import org.example.Map.Characters.NPC;
import org.example.Map.GameMap;
import org.example.Map.Loader.Data.TiledMapData;
import org.example.Map.Loader.Data.TiledObjectData;
import org.example.Map.Objects.Door;
import org.example.Map.Objects.GameMapObject;
import org.example.Map.Objects.Wall;
import org.example.States.SpriteStates;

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
    public static GameMap loadMap(String path) {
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

                    obj = new Door(objData.width, objData.height, objData.x, objData.y, targetMapID, targetX, targetY);
                    break;

                case "WALL":
                    obj = new Wall(objData.width, objData.height, objData.x, objData.y);
                    break;

                case "NPC":
                    map.addCharacter(loadNPC(objData));
                    break;
            }

            if(obj != null) {
                map.addObject(obj);
            }
        }

        return map;
    }

    private static NPC loadNPC(TiledObjectData objData) {
        String characterName = objData.name;
        String dialogueId = objData.properties.get("dialogue").toString();

        Map<SpriteStates, String> sprites = loadSprites(characterName);

        DialogueScene dialogueScene = DialogueLoader.load("C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\dialogues\\" + dialogueId + ".json");
        System.out.println(dialogueId);

        return new NPC(
                16,
                16,
                objData.x / 16,
                objData.y / 16,
                sprites,
                dialogueScene
        );
    }

    public static Map<SpriteStates, String> loadSprites(String characterName) {
        Map<SpriteStates, String> sprites = new HashMap<>();

        String basePath = "sprites/characters/" + characterName.toLowerCase() + "/";

        sprites.put(SpriteStates.STILL,"C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\sprites\\characters\\shuichi\\STILL.png");
        sprites.put(SpriteStates.WALK1, "C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\sprites\\characters\\shuichi\\WALK1.png");
        sprites.put(SpriteStates.WALK2, "C:\\Users\\valor\\Documents\\Study\\Semestralka\\stadnvla\\Game\\src\\main\\resources\\sprites\\characters\\shuichi\\WALK2.png");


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

