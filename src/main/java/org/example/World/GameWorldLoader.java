package org.example.World;

import org.example.Map.Characters.Player;
import org.example.Map.GameMap;
import org.example.Map.Loader.MapLoader;
import org.example.Map.Loader.TiledLoader;
import org.example.States.Chapter;
import org.example.States.SpriteStates;
import org.example.UI.View.Renderers.BackgroundRenderer;
import org.example.utils.ResourceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class GameWorldLoader {
    private static final Logger LOG = LoggerFactory.getLogger(GameWorldLoader.class);

    public static GameWorld newGame() {
        String basePath = "/sprites/characters/Nagito Komaeda";
        Map<SpriteStates, String> sprites = new HashMap<>();
        sprites.put(SpriteStates.STILL, basePath + "/STILL.png");
        sprites.put(SpriteStates.WALK1, basePath + "/WALK1.png");

        var world = new GameWorld(new Player(16, 16, 12, 7, sprites, "Nagito Komaeda"));
        world.giveAllGifts();
        world.setCurrent_chapter(Chapter.PROLOGUE);
        world.setCurrent_day(1);
        enterDay(world);
        return world;
    }

    public static void enterDay(GameWorld world) {
        var player = world.getPlayer();
        enterDay(world, player.getX(), player.getY());
    }

    public static void enterDay(GameWorld world, double x, double y) {
        if (!loadDay(world)) return;

        var day = world.getStoryManager().getDayContent();
        var spawn = day.spawn();
        if (spawn != null && spawn.isValid()
                && (day.startMap() == null || day.startMap().equals(world.getCurrentMapID()))) {
            world.getPlayer().setPosition(spawn.x(), spawn.y());
        } else {
            world.getPlayer().setPosition(x, y);
        }
    }

    public static boolean loadDay(GameWorld world) {
        var story = world.getStoryManager();
        var day = story.getDayContent();
        String root = story.getRoot();
        try {
            var paths = day.maps() == null
                    ? ResourceLoader.list(root + "maps", ".tmj")
                    : day.maps().stream()
                        .filter(path -> path != null && !path.isBlank())
                        .map(path -> StoryManager.resolvePath(root, path)).toList();

            boolean loaded = false;
            for (String path : paths) {
                var data = TiledLoader.load(path);
                if (data.width <= 0 || data.height <= 0 || data.tileSets.isEmpty()) {
                    LOG.warn("Skipping unreadable map {}", path);
                    continue;
                }
                if (!loaded) {
                    world.getMaps().clear();
                    world.getCharacters().clear();
                    world.getBackgrounds().clear();
                    loaded = true;
                }
                var map = MapLoader.loadMap(path, world, data);
                world.addMap(map);
                world.getBackgrounds().put(map.getId(), BackgroundRenderer.renderBackground(data));
            }

            if (!loaded) {
                LOG.warn("No readable maps for {}", root);
                return false;
            }

            String start = day.startMap() == null ? "MyDorm" + world.getCurrent_day() : day.startMap();
            var map = world.getMaps().get(start);
            if (map == null) {
                LOG.warn("Start map {} not found for {}", start, root);
                map = world.getMaps().values().stream().min(Comparator.comparing(GameMap::getId)).orElseThrow();
            }
            world.setCurrentMap(map);
            world.setCurrent_phaze(story.getDayPhase());
            world.getDaytimeEvents().load(world.getMaps().values(), day.startEventId());
            return true;
        } catch (IOException exception) {
            LOG.warn("Cannot read maps for {}", root, exception);
            return false;
        }
    }
}
