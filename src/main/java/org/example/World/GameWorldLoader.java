package org.example.World;

import org.example.Map.Loader.MapLoader;
import org.example.Map.Loader.TiledLoader;
import org.example.UI.View.Renderers.BackgroundRenderer;
import org.example.utils.ResourceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class GameWorldLoader {
    private static final Logger LOG = LoggerFactory.getLogger(GameWorldLoader.class);

    public static void loadDay(GameWorld world) {
        String folder = world.getStoryManager().getRoot() + "maps";
        try {
            var paths = ResourceLoader.list(folder, ".tmj");
            if (paths.isEmpty()) {
                LOG.warn("No maps in {}", folder);
                return;
            }

            world.getMaps().clear();
            world.getCharacters().clear();
            world.getBackgrounds().clear();
            for (String path : paths) {
                var data = TiledLoader.load(path);
                if (data.width <= 0 || data.height <= 0 || data.tileSets.isEmpty()) {
                    LOG.warn("Skipping unreadable map {}", path);
                    continue;
                }
                var map = MapLoader.loadMap(path, world, data);
                world.addMap(map);
                world.getBackgrounds().put(map.getId(), BackgroundRenderer.renderBackground(data));
            }

            String start = "MyDorm" + world.getCurrent_day();
            var map = world.getMaps().get(start);
            if (map == null) map = world.getMaps().values().stream()
                    .min(java.util.Comparator.comparing(org.example.Map.GameMap::getId)).orElse(null);
            if (map != null) world.setCurrentMap(map);
        } catch (IOException exception) {
            LOG.warn("Cannot read maps in {}", folder, exception);
        }
    }
}
