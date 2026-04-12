package org.example.Map.Loader.Data;

import javafx.scene.image.Image;

/**
 * Represents a tileset used in a Tiled map
 * Giving tile an image, which is a segment of png
 * based on their global tile ID (gid)
 */
public class TiledTileSet {

    private final Image image;
    private final int tileWidth;
    private final int tileHeight;
    private final int columns;
    private final int firstGID;

    /**
     * Constuctor.
     * Uses {@link TiledTileSetInfo} to load everything needed
     * @param info contains all info requiered
     */
    public TiledTileSet(TiledTileSetInfo info) {
    }

    /**
     * Checks whether this tileset contains the given global tile ID
     *
     * @param gid global tile ID
     * @return true if the tile belongs to this tileset
     */
    public boolean contains(int gid) {
        return gid >= firstGID;
    }

    /**
     * Returns the image corresponding to tile Id
     *
     * @param gid global tile ID
     * @return image of the tile, or null if bad
     */
    public Image getTile(int gid) {
        return null;
    }

    public int getTileWidth() {
        return tileWidth;
    }

    public int getTileHeight() {
        return tileHeight;
    }

    public int getFirstGID() {
        return firstGID;
    }
}
