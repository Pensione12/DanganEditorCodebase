package org.example.Map.Loader.Data;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import org.example.utils.ImageLoader;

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
        this.image = ImageLoader.load(info.imagePath);
        this.tileWidth = info.tileWidth;
        this.tileHeight = info.tileHeight;
        this.columns = Math.max(1, (int) (image.getWidth() / tileWidth));
        this.firstGID = info.firstGID;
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
        if (gid <= 0) return null;
        if (image.getPixelReader() == null || image.getWidth() < tileWidth || image.getHeight() < tileHeight) {
            return new WritableImage(tileWidth, tileHeight);
        }

        int index = gid - firstGID;
        int x = (index % columns) * tileWidth;
        int y = (index / columns) * tileHeight;

        return new WritableImage(image.getPixelReader(), x, y, tileWidth, tileHeight);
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
