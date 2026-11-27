package org.example.Map.Loader.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Structure which stores data for eazier work with parsing
 */
public class TiledMapData {
    public int width;
    public int height;

    public List<int[][]> layers = new ArrayList<>();
    public List<TiledTileSet> tileSets = new ArrayList<>();
    public List<TiledObjectData> objects = new ArrayList<>();
}
