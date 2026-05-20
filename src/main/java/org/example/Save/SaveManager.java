package org.example.Save;

import org.example.Map.GameMap;
import org.example.Map.Objects.Item;
import org.example.Map.Objects.ItemType;
import org.example.States.Chapter;
import org.example.World.GameWorld;
import org.example.World.GameWorldLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;


/**
 * Saves and loads game state data.
 */
public class SaveManager {

    private static final Logger LOG = LoggerFactory.getLogger(SaveManager.class);
    private static final String SAVE_FILE = "save.properties";

    /**
     * Handles save behavior.
     * @param world GameWorld to save is current state
     */
    public static void save(GameWorld world) {
        try {
            LOG.info("INFO: Saving...");
            Properties save = new Properties();

            save.setProperty("chapter", world.getCurrent_chapter().name());
            save.setProperty("day", String.valueOf(world.getCurrent_day()));

            save.setProperty("mapID", world.getCurrentMap().getId());

            save.setProperty("playerX", String.valueOf(world.getPlayer().getX()));
            save.setProperty("playerY", String.valueOf(world.getPlayer().getY()));

            saveInventory(world, save);

            FileOutputStream out = new FileOutputStream(SAVE_FILE);
            save.store(out, "Game Save");

            LOG.info("INFO: Gave saved...");
            out.close();

        } catch (Exception e) {
            LOG.error("ERROR: Couldn't save. Excpetion {}", String.valueOf(e));
        }
    }

    /**
     * Handles save inventory behavior.
     * @param world GameWorld to take inventory
     * @param save value used by this operation.
     */
    private static void saveInventory(GameWorld world, Properties save) {
        int inventorySize = world.getPlayer().getInventory().size();

        save.setProperty("inventorySize", String.valueOf(inventorySize));

        for (int i = 0; i < inventorySize; i++) {
            Item item = world.getPlayer().getInventory().get(i);

            save.setProperty("inventory." + i + ".name", item.getName());
            save.setProperty("inventory." + i + ".type", item.getType().name());
            save.setProperty("inventory." + i + ".image", item.getImage());
        }
    }

    /**
     * Loads data from the path and converts it into the game data model.
     * @param world data to be inserted there
     */
    public static void load(GameWorld world) {
        try {
            LOG.info("INFO: Loading game...");
            Properties save = new Properties();

            FileInputStream in = new FileInputStream(SAVE_FILE);
            save.load(in);
            in.close();

            Chapter chapter = Chapter.valueOf(save.getProperty("chapter"));
            int day = Integer.parseInt(save.getProperty("day"));

            String mapID = save.getProperty("mapID");
            double playerX = Double.parseDouble(save.getProperty("playerX"));
            double playerY = Double.parseDouble(save.getProperty("playerY"));

            world.setCurrent_chapter(chapter);
            world.setCurrent_day(day);

            GameWorldLoader.loadDay(world);

            world.changeMap(
                    mapID,
                    (int) playerX,
                    (int) playerY
            );

            loadInventory(world, save);
            removePickedUpItemsFromAllMaps(world);

            LOG.info("INFO: Game loaded...");

        } catch (Exception e) {
            LOG.error("ERROR: Couldn't load a game. Exception {}", String.valueOf(e));
        }
    }


    /**
     * Handles remove picked up items from all maps behavior.
     * @param world gameworld for data
     */
    private static void removePickedUpItemsFromAllMaps(GameWorld world) {
        for (GameMap map : world.getMaps().values()) {
            map.getObjects().removeIf(obj -> {
                if (!(obj instanceof Item item)) {
                    return false;
                }

                return world.getPlayer().getInventory().stream()
                        .anyMatch(invItem -> invItem.getName().equals(item.getName()));
            });
        }
    }


    /**
     * Handles load inventory behavior.
     * @param world GameWorld for info
     * @param save save data
     */
    private static void loadInventory(GameWorld world, Properties save) {
        LOG.info("INFO: Loading inventory...");
        world.getPlayer().getInventory().clear();

        int inventorySize = Integer.parseInt(save.getProperty("inventorySize", "0"));

        for (int i = 0; i < inventorySize; i++) {
            String name = save.getProperty("inventory." + i + ".name");
            String typeText = save.getProperty("inventory." + i + ".type");
            String image = save.getProperty("inventory." + i + ".image");

            ItemType type = ItemType.valueOf(typeText);

            Item item = new Item(16, 16, 0, 0, name, type, image);

            world.getPlayer().addtoInventory(item);
        }
        LOG.info("INFO: Inventory loaded");
    }
}