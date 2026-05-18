package org.example.World;

import javafx.scene.image.WritableImage;
import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.Map.Loader.Data.TiledMapData;
import org.example.Map.Loader.MapLoader;
import org.example.Map.Loader.TiledLoader;
import org.example.UI.View.Renderers.BackgroundRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Map;

/**
 * Responsible for initializing the game world before gameplay starts
 * This class is intended to load game data for example:
 * name of the chapter
 * Maps
 * spawn positions
 *
 * from the file
 */
public class GameWorldLoader {
    private static final Logger LOG = LoggerFactory.getLogger(GameWorldLoader.class);
    /**
     * Loads world configuration from the given file
     *
     * @param world main instance of world to be cleaned and renewed
     */
    public static void loadDay(GameWorld world) {
        LOG.info("INFO: loading Day... {}", world.getCurrent_day());

        String folder = "Game/src/main/resources/Story/"
                + world.getCurrent_chapter().toString()
                + "/Day"
                + world.getCurrent_day()
                + "/maps";

        File mapsFolder = new File(folder);

        world.getMaps().clear();
        world.getBackgrounds().clear();

        LOG.debug("Looking for maps in: {}", mapsFolder.getAbsolutePath());

        for (File file : mapsFolder.listFiles()) {
            if (file.getName().endsWith(".tmj")) {
                GameMap map = MapLoader.loadMap(file.getPath(), world);
                world.addMap(map);

                TiledMapData tiledData = TiledLoader.load(file.getPath());
                WritableImage background = BackgroundRenderer.renderBackground(tiledData);

                world.getBackgrounds().put(map.getId(), background);
            }
        }

        if (!world.getMaps().isEmpty()) {
            world.setCurrentMap(world.getMaps().get("MyDorm"+world.getCurrent_day()));
        }
    }
}
