package org.example.Map.Loader;

import com.google.gson.*;
import org.example.Map.Loader.Data.TiledMapData;

/**
 * Loads and parses map data from Tiled TMJ files.
 *
 * Parses objects, layers, ids, into better format.
 * Loads all essential info for futher usage in {@link MapLoader}
 * and stores them in {@link TiledMapData}.
 *
 * Uses gson library for working with Jsons.
 */
public class TiledLoader {
    /**
     * Loads Tiled map data from a file.
     *
     * @param path path to the TMJ file
     * @return {@link TiledMapData} structure for holding info.
     */
    public static TiledMapData load(String path) {
        return null;
    }
}
