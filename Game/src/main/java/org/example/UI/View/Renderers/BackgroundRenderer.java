package org.example.UI.View.Renderers;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.Map.Loader.Data.TiledMapData;
import org.example.Map.Loader.Data.TiledTileSet;
import org.example.World.GameWorld;


/**
 * Renders static map content into a cached background image
 * Responcible for drawing layer of Tiled from structure {@link TiledMapData}
 * which can then be reused every frame without re rendering the entire map
 * This improves performance and keeps static world rendering separate
 * from dynamic rendering
 */
public class BackgroundRenderer {

    private static Image daytimeHudImage;

    private static void loadImages() {
        if (daytimeHudImage == null) {
            daytimeHudImage = new Image("file:"+"C:\\Users\\valor\\Downloads\\daytime_transparent.png");
        }
    }

    /**
     * Renders background of a map into an image
     *
     * @param mapdata parsed Tiled map data
     * @return background image containing all static tile layers
     */
    public static WritableImage renderBackground(TiledMapData mapdata) {
        int widthPixels = mapdata.width*16;
        int heightPixels = mapdata.height*16;

        WritableImage img = new WritableImage(widthPixels, heightPixels);

        Canvas temp = new Canvas(widthPixels, heightPixels);
        GraphicsContext gc = temp.getGraphicsContext2D();

        render(gc, mapdata);

        SnapshotParameters parameters = new SnapshotParameters();
        return temp.snapshot(parameters, img);
    }


    /**
     * {@link org.example.UI.View.GameView} will use it to render image
     *
     * @param gc graphics context for rendering
     * @param map map data to render
     */
    private static void render(GraphicsContext gc, TiledMapData map) {

        for (int[][] layer : map.layers) {
            drawLayer(gc, map, layer);
        }
    }

    /**
     * Draws one layer, method render uses it
     *
     * @param gc graphics context for rendering
     * @param map map data for rendering
     * @param layer layers to draw
     */
    private static void drawLayer(GraphicsContext gc, TiledMapData map, int[][] layer) {

        int height = layer.length;
        int width = layer[0].length;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                int gid = layer[y][x];
                if (gid == 0) {
                    continue;
                }

                TiledTileSet ts = findTileset(map, gid);
                if (ts == null) {
                    continue;
                }

                Image tileImage = ts.getTile(gid);
                if (tileImage == null) {
                    continue;
                }

                gc.drawImage(tileImage, x * ts.getTileWidth(), y * ts.getTileHeight());
            }
        }
    }

    /**
     * Finds the tileset that contains the given GlobalID (given by tiled)
     *
     * @param map map data with tilesets
     * @param gid global tile ID
     * @return tileset, or null if none is found
     */
    private static TiledTileSet findTileset(TiledMapData map, int gid) {
        TiledTileSet set = null;

        for (TiledTileSet ts : map.tileSets) {
            if (ts.contains(gid)) {
                if (set == null || ts.getFirstGID() > set.getFirstGID()) {
                    set = ts;
                }
            }
        }
        return set;
    }
}
