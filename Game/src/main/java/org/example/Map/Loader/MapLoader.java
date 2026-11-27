package org.example.Map.Loader;

import org.example.Map.GameMap;
import org.example.Map.Objects.Door;
import org.example.Map.Objects.GameMapObject;
import org.example.Map.Objects.Wall;

import java.io.FileReader;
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
        return null;
    }

    /**
     * Gets MapId for eazier refering
     *
     * @param path path to map
     * @return MapId typeof String
     */
    private static String getMapID(String path) {
        return null;
    }
}
