package org.example.World;

import javafx.scene.image.WritableImage;
import org.example.Map.GameMap;
import org.example.Map.Loader.Data.TiledMapData;
import org.example.Map.Loader.MapLoader;
import org.example.Map.Loader.TiledLoader;
import org.example.UI.View.Renderers.BackgroundRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;

/**
 * Responsible for initializing the game world before gameplay starts
 * This class is intended to load game data for example:
 * name of the chapter
 * Maps
 * spawn positions
 * from the file
 */
public class GameWorldLoader {
    private static final Logger LOG = LoggerFactory.getLogger(GameWorldLoader.class);
    /**
     * Reloads the world for the currently selected chapter and day.
     * Existing maps and backgrounds are cleared. Every {@code .tmj} file in the
     * current story day's maps folder is loaded, registered in the world, and
     * rendered into a cached background image. After loading, the default starting
     * map for the day is selected.
     *
     * @param world world instance that should receive the loaded day content
     */
    public static void loadDay(GameWorld world) {
        LOG.info("INFO: loading Day... {}", world.getCurrent_day());

        String folder = world.getStoryManager().getRoot() + "maps";
        File mapsFolder = resolveFolder(folder);
        if (mapsFolder == null) {
            LOG.error("ERROR: Maps folder not found for {}", folder);
            return;
        }

        world.getMaps().clear();
        world.getCharacters().clear();
        world.getBackgrounds().clear();

        LOG.debug("Looking for maps in: {}", mapsFolder.getAbsolutePath());

        File[] files = mapsFolder.listFiles();
        if (files == null) {
            LOG.error("ERROR: Maps folder is not readable: {}", mapsFolder.getAbsolutePath());
            return;
        }

        for (File file : files) {
            if (file.getName().endsWith(".tmj")) {
                GameMap map = MapLoader.loadMap(file.getPath(), world);
                world.addMap(map);

                TiledMapData tiledData = TiledLoader.load(file.getPath());
                LOG.info("tiled path" + file.getPath());
                WritableImage background = BackgroundRenderer.renderBackground(tiledData);

                world.getBackgrounds().put(map.getId(), background);
            }
        }

        if (!world.getMaps().isEmpty()) {
            world.setCurrentMap(world.getMaps().get("MyDorm"+world.getCurrent_day()));
        }
    }

    private static File resolveFolder(String resourceFolder) {
        String normalized = resourceFolder.replace('\\', '/');
        String relative = normalized.startsWith("/") ? normalized.substring(1) : normalized;

        File sourceTree = new File("src/main/resources", relative);
        if (sourceTree.isDirectory()) {
            return sourceTree;
        }

        File targetClasses = new File("target/classes", relative);
        if (targetClasses.isDirectory()) {
            return targetClasses;
        }

        URL resource = GameWorldLoader.class.getClassLoader().getResource(relative);
        if (resource != null) {
            try {
                File classpathDir = new File(resource.toURI());
                if (classpathDir.isDirectory()) {
                    return classpathDir;
                }
            } catch (URISyntaxException e) {
                LOG.debug("Could not resolve classpath folder {}", relative, e);
            }
        }

        return null;
    }
}
