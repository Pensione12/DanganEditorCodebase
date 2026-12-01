package org.example.Map.Loader.Data;

import java.util.HashMap;
import java.util.Map;


/**
 * Represents a single object from a Tiled object layer
 * Stores position, size, type, and custom properties defined in the editor
 */
public class TiledObjectData {

    /*
     * Type of object (for example {@link org.example.Map.Objects.Door} {@link org.example.Map.Objects.Wall}
     */
    public int id;
    public String type;
    public String name;
    public double x;
    public double y;

    public double width;
    public double height;

    /** Custom properties defined in tiled */
    public Map<String, Object> properties = new HashMap<String, Object>();
}
