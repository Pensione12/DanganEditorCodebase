package org.example.Map.Loader;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

public class TiledTileSet {

    private final Image image;
    private final int tileWidth;
    private final int tileHeight;
    private final int columns;
    private final int firstGID;

    public TiledTileSet(TiledTileSetInfo info) {
        this.image = new Image("file:"+info.imagePath);
        this.tileWidth = info.tileWidth;
        this.tileHeight = info.tileHeight;
        this.columns = (int) (image.getWidth() / tileWidth);
        this.firstGID = info.firstGID;
    }

    public boolean contains(int gid) {
        return gid >= firstGID;
    }

    public Image getTile(int gid) {
        if (gid <= 0) return null;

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
